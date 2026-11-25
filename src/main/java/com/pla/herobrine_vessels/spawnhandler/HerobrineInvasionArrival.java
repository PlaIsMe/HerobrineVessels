package com.pla.herobrine_vessels.spawnhandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** Shared natural/command arrival search. Never loads or generates a target chunk. */
public final class HerobrineInvasionArrival {
    private static final int MIN_DISTANCE = 8;
    private static final int MAX_DISTANCE = 48;
    private static final int SECTORS = 8;
    private static final int MAX_FORMATION_RELIEF = 2;
    public enum Target { ANY, PLAYER, VILLAGE }
    public record Landing(Vec3 center, float yaw) {}
    public record Formation(Vec3 greg, Vec3 left, Vec3 right, Vec3 rear) {}
    public record SearchResult(@Nullable Landing landing, boolean targetsFound, @Nullable UUID targetId, Vec3 anchor) {}
    private record Anchor(Vec3 position, @Nullable UUID entityId) {}

    private HerobrineInvasionArrival() {}

    public static SearchResult find(ServerLevel level, Vec3 origin, Target target) {
        List<Anchor> targets = new ArrayList<>();
        if (target == Target.VILLAGE) {
            level.getPoiManager().getInRange(type -> type.is(PoiTypeTags.VILLAGE), BlockPos.containing(origin),
                    128, PoiManager.Occupancy.IS_OCCUPIED)
                    .filter(poi -> level.hasChunkAt(poi.getPos()) && level.isVillage(poi.getPos()))
                    .forEach(poi -> targets.add(new Anchor(Vec3.atBottomCenterOf(poi.getPos()), null)));
        } else {
            AABB area = new AABB(origin, origin).inflate(128.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive()
                    && (entity instanceof Player player && !player.isSpectator()
                    || target == Target.ANY && entity instanceof Villager))) {
                targets.add(new Anchor(entity.position(), entity.getUUID()));
            }
        }
        Collections.shuffle(targets, new Random(level.random.nextLong()));
        for (Anchor anchor : targets) {
            Landing landing = findInvasionAround(level, anchor.position());
            if (landing != null) return new SearchResult(landing, true, anchor.entityId(), anchor.position());
        }
        return new SearchResult(null, !targets.isEmpty(), null, origin);
    }

    @Nullable
    public static Landing findAround(ServerLevel level, Vec3 anchor) {
        return findAround(level, anchor, false);
    }

    @Nullable
    public static Landing findInvasionAround(ServerLevel level, Vec3 anchor) {
        return findAround(level, anchor, true);
    }

    /** Prefer a site near the target. Search farther for a clearing if the first ring is blocked. */
    @Nullable
    private static Landing findAround(ServerLevel level, Vec3 anchor, boolean invasion) {
        int anchorX = Mth.floor(anchor.x);
        int anchorZ = Mth.floor(anchor.z);
        double rotation = level.random.nextDouble() * Math.PI * 2;
        int inner = MIN_DISTANCE;
        for (int outer : new int[]{18, 32, MAX_DISTANCE}) {
            List<List<BlockPos>> sectors = new ArrayList<>(SECTORS);
            for (int i = 0; i < SECTORS; i++) sectors.add(new ArrayList<>());
            for (int dx = -outer; dx <= outer; dx++) {
                for (int dz = -outer; dz <= outer; dz++) {
                    int distance = dx * dx + dz * dz;
                    if (distance < inner * inner || distance >= outer * outer) continue;
                    int sector = Math.floorMod(Mth.floor((Math.atan2(dz, dx) - rotation) * SECTORS / (Math.PI * 2)), SECTORS);
                    sectors.get(sector).add(new BlockPos(anchorX + dx, level.getMinBuildHeight(), anchorZ + dz));
                }
            }
            Random random = new Random(level.random.nextLong());
            // Equal opportunity for every direction, even when one side has more open ground.
            Collections.shuffle(sectors, random);
            for (List<BlockPos> sector : sectors) {
                Collections.shuffle(sector, random);
                for (BlockPos column : sector) {
                    Vec3 center = surfaceAt(level, column.getX() + .5, column.getZ() + .5);
                    if (center == null) continue;
                    float yaw = (float) Math.toDegrees(Math.atan2(center.x - anchor.x, anchor.z - center.z));
                    Landing landing = new Landing(center, yaw);
                    if ((!invasion || formation(level, landing) != null) && isUnoccupied(level, center)) return landing;
                }
            }
            inner = outer;
        }
        return null;
    }

    @Nullable
    public static Formation availableFormation(ServerLevel level, Landing landing) {
        Vec3 center = landing.center();
        Vec3 surface = surfaceAt(level, center.x, center.z);
        if (surface == null || surface.y != center.y || !isUnoccupied(level, center)) return null;
        return formation(level, landing);
    }

    private static boolean isUnoccupied(ServerLevel level, Vec3 center) {
        return level.getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(3.5, 4, 3.5),
                entity -> entity.isAlive() && (entity instanceof Player player && !player.isSpectator() || entity instanceof Villager)).isEmpty();
    }

    @Nullable
    private static Formation formation(ServerLevel level, Landing landing) {
        Vec3 center = landing.center();
        double yaw = Math.toRadians(landing.yaw());
        double x = Math.sin(yaw);
        double z = Math.cos(yaw);
        Vec3 greg = surfaceAt(level, center.x - x, center.z + z);
        Vec3 left = surfaceAt(level, center.x + z, center.z + x);
        Vec3 right = surfaceAt(level, center.x - z, center.z - x);
        Vec3 rear = surfaceAt(level, center.x + x, center.z - z);
        for (Vec3 spot : new Vec3[]{greg, left, right, rear}) {
            if (spot == null || Math.abs(spot.y - center.y) > MAX_FORMATION_RELIEF) return null;
        }
        return new Formation(greg, left, right, rear);
    }

    @Nullable
    private static Vec3 surfaceAt(ServerLevel level, double x, double z) {
        // Include the neighbor cells consulted by block collision shapes. Never load a chunk to validate a spot.
        int minX = Mth.floor(x - 1.31);
        int maxX = Mth.floor(x + 1.31);
        int minZ = Mth.floor(z - 1.31);
        int maxZ = Mth.floor(z + 1.31);
        int blockX = Mth.floor(x);
        int blockZ = Mth.floor(z);
        BlockPos column = new BlockPos(blockX, level.getMinBuildHeight(), blockZ);
        if (!level.hasChunkAt(column) || !level.hasChunkAt(new BlockPos(minX, column.getY(), minZ))
                || !level.hasChunkAt(new BlockPos(minX, column.getY(), maxZ))
                || !level.hasChunkAt(new BlockPos(maxX, column.getY(), minZ))
                || !level.hasChunkAt(new BlockPos(maxX, column.getY(), maxZ))) return null;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, blockX, blockZ);
        if (y - 2 < level.getMinBuildHeight() || y + 2 >= level.getMaxBuildHeight()) return null;
        BlockPos feet = new BlockPos(blockX, y, blockZ);
        BlockPos floor = feet.below();
        var support = level.getBlockState(floor);
        if (!level.canSeeSky(feet) || support.is(BlockTags.LEAVES) || support.is(BlockTags.LOGS)
                || support.is(BlockTags.CAMPFIRES) || support.is(Blocks.MAGMA_BLOCK) || support.is(Blocks.CACTUS)
                || !support.getFluidState().isEmpty() || !support.isFaceSturdy(level, floor, Direction.UP)) return null;

        AABB body = new AABB(x - .31, y, z - .31, x + .31, y + 1.85, z + .31);
        var border = level.getWorldBorder();
        if (body.minX < border.getMinX() || body.maxX > border.getMaxX()
                || body.minZ < border.getMinZ() || body.maxZ > border.getMaxZ()) return null;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(body.minX, body.minY, body.minZ),
                BlockPos.containing(body.maxX, body.maxY, body.maxZ))) {
            var state = level.getBlockState(pos);
            if (!state.getFluidState().isEmpty() || state.is(BlockTags.FIRE) || state.is(Blocks.POWDER_SNOW)
                    || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.WITHER_ROSE)) return null;
        }
        return level.getBlockCollisions(null, body).iterator().hasNext() ? null : new Vec3(x, y, z);
    }
}
