package com.pla.herobrine_vessels.entity;

import com.pla.herobrine_vessels.world.VoidSlashTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.network.NetworkHooks;

import java.util.ArrayList;
import java.util.List;

/** One tracked visual actor for both terrain halves. Late trackers receive the original clock and full snapshot. */
public final class VoidSlashTerrainEntity extends Entity implements IEntityAdditionalSpawnData {
    private Vec3 forward = new Vec3(0, 0, 1);
    private List<VoidSlashTerrain.Cell> cells = List.of();
    private long start;
    private float lift = 1.5F, tilt = 5;
    private AABB renderBounds;

    public VoidSlashTerrainEntity(EntityType<? extends VoidSlashTerrainEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
        setInvulnerable(true);
    }

    public void initialize(Vec3 origin, Vec3 direction, long start, float lift, float tilt, List<VoidSlashTerrain.Cell> cells) {
        setPos(origin);
        this.forward = direction;
        this.start = start;
        this.lift = lift;
        this.tilt = tilt;
        this.cells = List.copyOf(cells);
        updateRenderBounds();
    }

    public Vec3 forward() { return forward; }
    public List<VoidSlashTerrain.Cell> cells() { return cells; }
    public float age(float partial) { return (float) (level().getGameTime() - start) + partial; }
    public float lift() { return lift; }
    public float tilt() { return tilt; }
    private void updateRenderBounds() {
        AABB bounds = new AABB(position(), position());
        for (var cell : cells) bounds = bounds.minmax(new AABB(cell.pos()));
        renderBounds = bounds.inflate(3);
    }
    @Override public AABB getBoundingBoxForCulling() { return renderBounds == null ? getBoundingBox().inflate(16) : renderBounds; }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 128 * 128; }
    @Override public void tick() {
        super.tick();
        // Keep the reassembled visual briefly while clients rebuild the restored chunk meshes.
        if (!level().isClientSide && age(0) >= VoidSlashTerrain.DURATION + 8) discard();
    }
    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }

    @Override public void writeSpawnData(FriendlyByteBuf buffer) {
        buffer.writeDouble(forward.x).writeDouble(forward.y).writeDouble(forward.z);
        buffer.writeLong(start).writeFloat(lift).writeFloat(tilt);
        buffer.writeVarInt(cells.size());
        for (VoidSlashTerrain.Cell cell : cells) {
            buffer.writeBlockPos(cell.pos()).writeVarInt(Block.getId(cell.state()));
            // Client rendering needs display metadata (signs/banners), never container inventories.
            BlockEntity be = cell.blockEntity() == null ? null : BlockEntity.loadStatic(cell.pos(), cell.state(), cell.blockEntity());
            CompoundTag visual = be == null ? null : be.getUpdateTag();
            if (visual != null) {
                visual.putString("id", cell.blockEntity().getString("id"));
                visual.putInt("x", cell.pos().getX()); visual.putInt("y", cell.pos().getY()); visual.putInt("z", cell.pos().getZ());
            }
            buffer.writeNbt(visual);
        }
    }

    @Override public void readSpawnData(FriendlyByteBuf buffer) {
        forward = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        start = buffer.readLong(); lift = buffer.readFloat(); tilt = buffer.readFloat();
        int count = buffer.readVarInt();
        if (count < 0 || count > VoidSlashTerrain.MAX_BLOCKS) throw new IllegalArgumentException("Invalid void cut size");
        List<VoidSlashTerrain.Cell> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            BlockPos pos = buffer.readBlockPos();
            result.add(new VoidSlashTerrain.Cell(pos, Block.stateById(buffer.readVarInt()), buffer.readNbt()));
        }
        cells = List.copyOf(result);
        updateRenderBounds();
    }
}
