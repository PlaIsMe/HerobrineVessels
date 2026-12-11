package com.pla.herobrine_vessels.blockentity;

import com.pla.herobrine_vessels.util.VoidSlashCollision;
import com.pla.herobrine_vessels.world.VoidSlashTerrain;

import com.pla.herobrine_vessels.init.HerobrineVesselsModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Collision is synchronized; the independent original-cell recovery copy stays server-side. */
public final class VoidSlashSpaceBlockEntity extends BlockEntity {
    private VoxelShape collision = Shapes.empty();
    private CompoundTag recovery;
    public VoidSlashSpaceBlockEntity(BlockPos pos, BlockState state) {
        super(HerobrineVesselsModBlockEntities.VOID_SLASH_SPACE.get(), pos, state);
    }
    public VoxelShape collision() { return collision; }
    public void initialize(VoxelShape shape) { collision = shape; setChanged(); }
    public void initialize(VoxelShape shape, UUID cut, long finish, VoidSlashTerrain.Cell cell) {
        recovery = new CompoundTag();
        recovery.putUUID("Cut", cut);
        recovery.putLong("Finish", finish);
        recovery.put("State", NbtUtils.writeBlockState(cell.state()));
        if (cell.blockEntity() != null) recovery.put("BlockEntity", cell.blockEntity().copy());
        initialize(shape);
    }
    public CompoundTag recovery() { return recovery; }
    public static void serverTick(Level level, BlockPos pos, BlockState state, VoidSlashSpaceBlockEntity cell) {
        if (level instanceof ServerLevel server && level.getGameTime() % 20 == 0 && cell.recovery != null)
            VoidSlashTerrain.recoverCell(server, cell);
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (recovery != null) tag.put("Recovery", recovery.copy());
        saveCollision(tag);
    }
    private void saveCollision(CompoundTag tag) {
        ListTag boxes = new ListTag();
        for (AABB box : collision.toAabbs()) {
            ListTag values = new ListTag();
            for (double d : new double[]{box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ}) values.add(DoubleTag.valueOf(d));
            boxes.add(values);
        }
        tag.put("Collision", boxes);
    }
    @Override public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        recovery = tag.contains("Recovery", Tag.TAG_COMPOUND) ? tag.getCompound("Recovery").copy() : null;
        List<AABB> boxes = new ArrayList<>();
        for (Tag raw : tag.getList("Collision", Tag.TAG_LIST)) {
            ListTag b = (ListTag) raw;
            if (b.size() == 6) boxes.add(new AABB(b.getDouble(0), b.getDouble(1), b.getDouble(2), b.getDouble(3), b.getDouble(4), b.getDouble(5)));
        }
        collision = VoidSlashCollision.union(boxes);
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveCollision(tag);
        return tag;
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
