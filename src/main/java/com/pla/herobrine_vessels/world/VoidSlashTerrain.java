package com.pla.herobrine_vessels.world;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.blockentity.VoidSlashSpaceBlockEntity;
import com.pla.herobrine_vessels.util.VoidSlashCollision;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.pla.herobrine_vessels.util.VoidLiftMotion;
import com.pla.herobrine_vessels.util.VoidSlashFeedback;
import com.pla.herobrine_vessels.entity.VoidSlashEntity;
import com.pla.herobrine_vessels.entity.VoidSlashTerrainEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayDeque;
import java.util.HashSet;
import net.minecraft.world.phys.shapes.Shapes;

/** Bounded, dimension-local restoration journal. The animation entity never owns the only copy of terrain. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class VoidSlashTerrain extends SavedData {
    public static final double HALF_WIDTH = 4.25, TOP_HEIGHT = 12.0;
    public static final int HOLD_TICKS = VoidLiftMotion.RELEASE, RETURN_TICKS = VoidLiftMotion.FALL_TICKS, DURATION = HOLD_TICKS + RETURN_TICKS;
    public static final int MAX_BLOCKS = 1536, MAX_ACTIVE = 32;
    private static final String KEY = "herobrine_void_slash_terrain";
    private final Map<UUID, Cut> cuts = new LinkedHashMap<>();
    private final Map<UUID, Cut> recoveryHistory = new LinkedHashMap<>();
    private final Map<UUID, List<Cell>> orphanedCells = new LinkedHashMap<>();
    private final Map<UUID, Long> retryAfter = new LinkedHashMap<>();

    public record Cell(BlockPos pos, BlockState state, CompoundTag blockEntity) {}
    public record Cut(UUID id, long finish, List<Cell> cells, boolean reservedOnly) {
        public Cut(UUID id, long finish, List<Cell> cells) { this(id, finish, cells, false); }
    }

    public static VoidSlashTerrain get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(VoidSlashTerrain::new, (tag, registries) -> load(level, tag), null), KEY);
    }

    public static Vec3 right(Vec3 forward) {
        Vec3 side = new Vec3(forward.z, 0, -forward.x);
        return side.lengthSqr() < 1.0E-8 ? new Vec3(1, 0, 0) : side.normalize();
    }

    public static Vec3 normal(Vec3 forward) {
        return forward.cross(right(forward)).normalize();
    }

    public static boolean touchesTerrain(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 step = to.subtract(from), forward = step.normalize(), side = right(forward), normal = normal(forward);
        double radius = (Math.abs(normal.x) + Math.abs(normal.y) + Math.abs(normal.z)) * 0.5;
        double alongRadius = (Math.abs(forward.x) + Math.abs(forward.y) + Math.abs(forward.z)) * 0.5;
        double sideRadius = (Math.abs(side.x) + Math.abs(side.z)) * 0.5;
        AABB sweep = new AABB(from.add(side.scale(HALF_WIDTH)), from.subtract(side.scale(HALF_WIDTH)))
                .minmax(new AABB(to.add(side.scale(HALF_WIDTH)), to.subtract(side.scale(HALF_WIDTH)))).inflate(1.0E-7);
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(sweep.minX, sweep.minY, sweep.minZ), BlockPos.containing(sweep.maxX, sweep.maxY, sweep.maxZ))) {
            Vec3 relative = Vec3.atCenterOf(pos).subtract(from);
            double height = relative.dot(normal);
            if (height + radius <= 1.0E-7 || height - radius > 1.0E-7 || Math.abs(relative.dot(side)) > HALF_WIDTH + sideRadius
                    || relative.dot(forward) < -alongRadius || relative.dot(forward) > step.length() + alongRadius) continue;
            if (!level.hasChunkAt(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (canCut(state) && !state.getCollisionShape(level, pos).isEmpty()) return true;
        }
        return false;
    }

    private static boolean canCut(BlockState state) {
        // Lootr keeps player-specific loot and opener state on the world container.
        return !state.isAir() && !state.is(HerobrineVesselsModBlocks.VOID_SLASH_SPACE.get())
                && (!state.hasBlockEntity() || !"lootr".equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace()));
    }

    public static void begin(ServerLevel level, Vec3 origin, Vec3 forward) {
        VoidSlashTerrain journal = get(level);
        if (journal.cuts.values().stream().filter(c -> c.finish() > 0).count() >= MAX_ACTIVE) { return; }
        Vec3 side = right(forward), normal = normal(forward);
        Map<BlockPos, BlockState> candidates = new LinkedHashMap<>();
        ArrayDeque<BlockPos> frontier = new ArrayDeque<>();
        double alongRadius = (Math.abs(forward.x) + Math.abs(forward.y) + Math.abs(forward.z)) * 0.5;
        double acrossRadius = (Math.abs(side.x) + Math.abs(side.z)) * 0.5;
        double cubeRadius = (Math.abs(normal.x) + Math.abs(normal.y) + Math.abs(normal.z)) * 0.5;
        AABB scan = new AABB(origin, origin);
        for (int a = 0; a < 2; a++) for (int b = -1; b <= 1; b += 2) for (int c = 0; c < 2; c++) {
            Vec3 corner = origin.add(forward.scale(a * VoidSlashEntity.MAX_RANGE)).add(side.scale(b * HALF_WIDTH)).add(normal.scale(c * TOP_HEIGHT));
            scan = scan.minmax(new AABB(corner, corner));
        }
        // Only the seam and its upper side can move. Entirely lower voxels remain native world terrain.
        for (BlockPos mutable : BlockPos.betweenClosed(BlockPos.containing(scan.minX, scan.minY, scan.minZ),
                BlockPos.containing(scan.maxX, scan.maxY, scan.maxZ))) {
            Vec3 relative = Vec3.atCenterOf(mutable).subtract(origin);
            double along = relative.dot(forward), across = relative.dot(side), height = relative.dot(normal);
            if (along + alongRadius <= 1.0E-7 || along - alongRadius >= VoidSlashEntity.MAX_RANGE - 1.0E-7
                    || Math.abs(across) - acrossRadius >= HALF_WIDTH || height + cubeRadius <= 1.0E-7
                    || height - cubeRadius >= TOP_HEIGHT - 1.0E-7) continue;
            if (level.isOutsideBuildHeight(mutable) || !level.getWorldBorder().isWithinBounds(mutable)) continue;
            if (!level.hasChunkAt(mutable)) { return; }
            BlockState state = level.getBlockState(mutable);
            // Keep ownership exclusive without vetoing the unreserved remainder of a close or overlapping shot.
            if (!canCut(state)) continue;
            BlockPos pos = mutable.immutable();
            candidates.put(pos, state);
            if (height - cubeRadius <= 1.0E-7) {
                for (AABB box : state.getCollisionShape(level, pos).toAabbs()) {
                    Vec3 center = box.getCenter().add(Vec3.atLowerCornerOf(pos)).subtract(origin);
                    double radius = (Math.abs(normal.x) * box.getXsize() + Math.abs(normal.y) * box.getYsize() + Math.abs(normal.z) * box.getZsize()) * 0.5;
                    double distance = center.dot(normal);
                    if (distance - radius <= 1.0E-7 && distance + radius > 1.0E-7) { frontier.add(pos); break; }
                }
            }
        }

        // Disconnected roofs, foliage and neighboring structures above empty space are not cut.
        List<Cell> cells = new ArrayList<>();
        var visited = new HashSet<BlockPos>();
        while (!frontier.isEmpty()) {
            BlockPos pos = frontier.removeFirst();
            if (!visited.add(pos)) continue;
            BlockState state = candidates.get(pos);
            if (state == null) continue;
            BlockEntity be = level.getBlockEntity(pos);
            cells.add(new Cell(pos, state, be == null ? null : be.saveWithFullMetadata(level.registryAccess())));
            if (cells.size() > MAX_BLOCKS) return;
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (candidates.containsKey(next) && !visited.contains(next)) frontier.addLast(next);
            }
        }
        if (cells.isEmpty()) return;

        // Sample before replacing any neighbor so connected stairs/fences retain their original collision.
        Map<BlockPos, VoxelShape> collision = new LinkedHashMap<>();
        List<Cell> visualCells = new ArrayList<>(cells.size());
        for (Cell cell : cells) {
            double height = Vec3.atCenterOf(cell.pos()).subtract(origin).dot(normal);
            collision.put(cell.pos(), height - cubeRadius >= -1.0E-7 ? Shapes.empty()
                    : VoidSlashCollision.lower(cell.state().getCollisionShape(level, cell.pos()),
                    origin.subtract(Vec3.atLowerCornerOf(cell.pos())), normal));
            visualCells.add(cell.blockEntity() == null ? cell : captureVisualCell(level, cell));
        }

        VoidSlashTerrainEntity actor = HerobrineVesselsModEntities.VOID_SLASH_TERRAIN.get().create(level);
        if (actor == null) { return; }
        long start = level.getGameTime();
        Cut cut = new Cut(actor.getUUID(), start + DURATION, cells);
        actor.initialize(origin, forward, start, 1.0F + level.random.nextFloat(),
                (level.random.nextBoolean() ? 1 : -1) * (3.5F + level.random.nextFloat() * 2.5F), visualCells);
        journal.cuts.put(cut.id(), cut);
        journal.setDirty();
        // Flush the recovery record before touching chunks; it also survives an entity /kill or unload.

        level.getDataStorage().save();

        BlockState space = HerobrineVesselsModBlocks.VOID_SLASH_SPACE.get().defaultBlockState();
        for (Cell cell : cells) {
            // Avoid container onRemove dropping inventories. Full metadata lives in the journal.
            level.removeBlockEntity(cell.pos());
            level.setBlock(cell.pos(), space, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            if (level.getBlockEntity(cell.pos()) instanceof VoidSlashSpaceBlockEntity reserved) {
                reserved.initialize(collision.get(cell.pos()), cut.id(), cut.finish(), cell);
                level.sendBlockUpdated(cell.pos(), space, space, Block.UPDATE_CLIENTS);
            }
        }

        VoidSlashFeedback.cut(level, origin, forward, cells);
        boolean spawned = level.addFreshEntity(actor);

        if (!spawned) journal.restore(level, cut);
    }

    private static Cell captureVisualCell(ServerLevel level, Cell cell) {
        BlockPos pos = cell.pos();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null || blockEntity.getLevel() != level || blockEntity.isRemoved()) {
            return new Cell(pos, cell.state(), null);
        }
        // Capture the normal client update while the block entity still belongs to the world.
        // The full restoration snapshot, including inventories, stays in the server journal.
        CompoundTag visual = blockEntity.getUpdateTag(level.registryAccess()).copy();
        visual.putString("id", cell.blockEntity().getString("id"));
        visual.putInt("x", pos.getX());
        visual.putInt("y", pos.getY());
        visual.putInt("z", pos.getZ());
        return new Cell(pos, cell.state(), visual);
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        VoidSlashTerrain data = get(level);
        for (var entry : data.orphanedCells.entrySet()) data.restore(level, new Cut(entry.getKey(), 0, entry.getValue(), true));
        data.orphanedCells.clear();
        for (Cut cut : List.copyOf(data.cuts.values())) {
            if (level.getGameTime() >= cut.finish() && level.getGameTime() >= data.retryAfter.getOrDefault(cut.id(), 0L)) data.restore(level, cut);
        }
    }

    private void restore(ServerLevel level, Cut cut) {
        if (cut.cells().isEmpty()) { cuts.remove(cut.id()); setDirty(); return; }

        AABB bounds = new AABB(cut.cells().get(0).pos());
        for (Cell cell : cut.cells()) bounds = bounds.minmax(new AABB(cell.pos()));
        Map<LivingEntity, Vec3> anchored = new LinkedHashMap<>();
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, bounds.inflate(2), VoidMobCut::isAnchored))
            anchored.put(entity, entity.position());
        List<Cell> pending = new ArrayList<>();
        List<Cell> restored = new ArrayList<>();
        for (Cell cell : cut.cells()) {
            if (!level.hasChunkAt(cell.pos())) { pending.add(cell); continue; }
            BlockState current = level.getBlockState(cell.pos());
            if (cut.reservedOnly() && !current.is(HerobrineVesselsModBlocks.VOID_SLASH_SPACE.get())) continue;
            if (level.getBlockEntity(cell.pos()) instanceof VoidSlashSpaceBlockEntity space && space.recovery() != null
                    && !space.recovery().getUUID("Cut").equals(cut.id())) continue;
            // A command/mod can replace the protected space. Keep the recovery record instead of overwriting it.
            if (!current.is(HerobrineVesselsModBlocks.VOID_SLASH_SPACE.get()) && !current.isAir()) {
                if (!current.equals(cell.state())) pending.add(cell);
                continue;
            }
            // As the upper surface rejoins, raise standing entities out of newly filled collision.
            Block.pushEntitiesUp(current, cell.state(), level, cell.pos());
            level.setBlock(cell.pos(), cell.state(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            if (cell.blockEntity() != null) {
                BlockEntity blockEntity = level.getBlockEntity(cell.pos());
                if (blockEntity != null) {
                    blockEntity.loadWithComponents(cell.blockEntity().copy(), level.registryAccess());
                    blockEntity.setChanged();
                    level.sendBlockUpdated(cell.pos(), cell.state(), cell.state(), Block.UPDATE_CLIENTS);
                }
            }
            restored.add(cell);
        }
        // Another, newer body cut must follow the repaired floor rather than pulling its victim back inside it.
        anchored.forEach((entity, position) -> {
            if (entity.position().distanceToSqr(position) > 1.0E-8) VoidMobCut.followRestoredGround(entity);
        });
        // Restore the entire structure before notifying support-dependent blocks or redstone.
        for (Cell cell : restored) level.blockUpdated(cell.pos(), cell.state().getBlock());
        if (pending.isEmpty()) {
            cuts.remove(cut.id());
            retryAfter.remove(cut.id());
            // finish=0 is recovery after a restart, which must not replay old impact sounds.
            if (cut.finish() > 0 && !restored.isEmpty()) {
                Vec3 center = Vec3.ZERO;
                for (Cell cell : restored) center = center.add(Vec3.atCenterOf(cell.pos()));
                VoidSlashFeedback.merge(level, center.scale(1.0 / restored.size()), true);
            }
        }
        else {
            cuts.put(cut.id(), new Cut(cut.id(), cut.finish(), pending, cut.reservedOnly()));
            retryAfter.put(cut.id(), level.getGameTime() + 20);
        }
        // Chunk saves and SavedData writes are not atomic. Retain recent completed snapshots for stale chunk recovery.
        if (!cut.reservedOnly()) {
            recoveryHistory.putIfAbsent(cut.id(), new Cut(cut.id(), 0, cut.cells(), true));
            while (recoveryHistory.size() > 64) recoveryHistory.remove(recoveryHistory.keySet().iterator().next());
        }
        if (pending.size() != cut.cells().size()) setDirty();
    }

    private static VoidSlashTerrain load(ServerLevel level, CompoundTag tag) {
        VoidSlashTerrain data = new VoidSlashTerrain();
        List<Tag> saved = new ArrayList<>(tag.getList("Recovery", Tag.TAG_COMPOUND));
        saved.addAll(tag.getList("Cuts", Tag.TAG_COMPOUND));
        for (Tag entry : saved) {
            CompoundTag cut = (CompoundTag) entry;
            List<Cell> cells = new ArrayList<>();
            for (Tag raw : cut.getList("Cells", Tag.TAG_COMPOUND)) {
                CompoundTag cell = (CompoundTag) raw;
                cells.add(new Cell(BlockPos.of(cell.getLong("Pos")), NbtUtils.readBlockState(
                        level.holderLookup(Registries.BLOCK), cell.getCompound("State")),
                        cell.contains("BlockEntity") ? cell.getCompound("BlockEntity") : null));
            }
            UUID id = cut.getUUID("Id");
            // Visual actors are transient. On a world restart restore as soon as each affected chunk is loaded.
            if (!cells.isEmpty()) {
                Cut record = new Cut(id, 0, cells, true);
                data.cuts.put(id, record);
                data.recoveryHistory.put(id, record);
            }
        }
        return data;
    }

    public static void recoverCell(ServerLevel level, VoidSlashSpaceBlockEntity space) {
        CompoundTag tag = space.recovery();
        if (tag == null || !tag.hasUUID("Cut")) return;
        VoidSlashTerrain journal = get(level);
        UUID id = tag.getUUID("Cut");
        if (journal.cuts.containsKey(id)) return;
        // A cell saved during a cut can outlive the central journal after an interrupted save.
        Cell cell = new Cell(space.getBlockPos(), NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK), tag.getCompound("State")),
                tag.contains("BlockEntity") ? tag.getCompound("BlockEntity").copy() : null);
        journal.orphanedCells.computeIfAbsent(id, key -> new ArrayList<>()).add(cell);
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("Cuts", saveCuts(cuts));
        tag.put("Recovery", saveCuts(recoveryHistory));
        return tag;
    }

    private static ListTag saveCuts(Map<UUID, Cut> records) {
        ListTag list = new ListTag();
        for (Cut cut : records.values()) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Id", cut.id());
            ListTag cells = new ListTag();
            for (Cell cell : cut.cells()) {
                CompoundTag value = new CompoundTag();
                value.putLong("Pos", cell.pos().asLong());
                value.put("State", NbtUtils.writeBlockState(cell.state()));
                if (cell.blockEntity() != null) value.put("BlockEntity", cell.blockEntity());
                cells.add(value);
            }
            entry.put("Cells", cells);
            list.add(entry);
        }
        return list;
    }
}
