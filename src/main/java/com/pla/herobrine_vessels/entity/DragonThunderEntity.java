package com.pla.herobrine_vessels.entity;

import com.pla.herobrine_vessels.client.engine.DragonThunderImpactVfx;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;

import com.pla.herobrine_vessels.item.EnderSlayerScytheItem;
import com.pla.annoyinglib.util.ScreenShakeUtil;
import com.pla.annoyinglib.util.WeaponEnchantmentDamageUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DragonThunderEntity extends Entity {
    public static final int STRIKE_START = 50;
    private static final EntityDataAccessor<Integer> CAST_AGE = SynchedEntityData.defineId(DragonThunderEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> STRIKE_CELL = SynchedEntityData.defineId(DragonThunderEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Vector3f> STRIKE_OFFSET = SynchedEntityData.defineId(DragonThunderEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> STRIKE_FACE = SynchedEntityData.defineId(DragonThunderEntity.class, EntityDataSerializers.INT);
    public HerobrineDragonEntity caster;
    public LivingEntity target;
    public double endPosX;
    public double endPosY;
    public double endPosZ;
    public double collidePosX;
    public double collidePosY;
    public double collidePosZ;
    public boolean on;
    public Direction blockSide;
    private int power;
    private static final EntityDataAccessor<Integer> DURATION;
    private static final EntityDataAccessor<Integer> CASTER;
    private float yaw;
    private float pitch;
    private Vec3 targetPos;
    private boolean playSound = false;

    public DragonThunderEntity(EntityType<? extends DragonThunderEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.on = true;
        this.blockSide = null;
        this.noCulling = true;
    }

    public DragonThunderEntity(EntityType<? extends DragonThunderEntity> type, Level world, HerobrineDragonEntity caster, LivingEntity target, double x, double y, double z, int duration, int pow) {
        this(type, world);
        this.caster = caster;
        this.target = target;
        this.setDuration(duration);
        this.setPower(pow);
        this.setPos(x, y, z);

        Vec3 from = new Vec3(x, y, z);
        Vec3 to = target.getEyePosition(1.0F);
        this.targetPos = to;

        float yawRad   = yawTowards(from, to);
        float pitchRad = pitchTowards(from, to);

        this.setYaw(yawRad);
        this.setPitch(pitchRad);

        if (!world.isClientSide) {
            this.setCasterID(caster.getId());
        }

        this.calculateEndPos();
    }

    protected void defineSynchedData() {
        this.entityData.define(CAST_AGE, 0);
        this.entityData.define(STRIKE_CELL, BlockPos.ZERO);
        this.entityData.define(STRIKE_OFFSET, new Vector3f());
        this.entityData.define(STRIKE_FACE, -1);
        this.entityData.define(DURATION, 0);
        this.entityData.define(CASTER, -1);
    }

    protected void readAdditionalSaveData(@NotNull CompoundTag compoundTag) {
    }

    protected void addAdditionalSaveData(@NotNull CompoundTag compoundTag) {
    }

    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public @NotNull PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    public float getYaw() {
        return this.yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public int getDuration() {
        return this.getEntityData().get(DURATION);
    }

    public void setDuration(int duration) {
        this.getEntityData().set(DURATION, duration);
    }

    public int getCasterID() {
        return this.getEntityData().get(CASTER);
    }

    public void setCasterID(int id) {
        this.getEntityData().set(CASTER, id);
    }

    public void setPower(int power) {
        this.power = power;
    }

    private float getDamage() {
        LivingEntity summoner = this.caster != null ? this.caster.getSummoner() : null;
        return WeaponEnchantmentDamageUtil.addSharpnessBonus((float) this.power, summoner, EnderSlayerScytheItem.class);
    }

    private static float yawTowards(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        return (float) Math.atan2(d.z, d.x);
    }

    private static float pitchTowards(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        double len = d.length();
        return len == 0 ? 0f : (float) Math.asin(d.y / len);
    }

    private void calculateEndPos() {
        double radius = 128.0;
        double yaw = this.getYaw();
        double pitch = this.getPitch();

        this.endPosX = this.getX() + radius * Math.cos(yaw) * Math.cos(pitch);
        this.endPosZ = this.getZ() + radius * Math.sin(yaw) * Math.cos(pitch);
        this.endPosY = this.getY() + radius * Math.sin(pitch);

    }

    private DragonThunderHitResult raytraceEntities(Level world, Vec3 from, Vec3 to) {
        DragonThunderHitResult result = new DragonThunderHitResult();
        result.setBlockHit(world.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)));
        if (result.blockHit != null) {
            Vec3 hitVec = result.blockHit.getLocation();
            BlockPos hitBlock = result.blockHit.getBlockPos();

            this.collidePosX = hitVec.x;
            this.collidePosY = hitVec.y;
            this.collidePosZ = hitVec.z;
            this.blockSide = result.blockHit.getDirection();

            boolean shouldBreak = true;

            if (this.target != null && this.target.isAlive()) {
                double hitDist2 = from.distanceToSqr(hitVec);
                double targetDist2 = from.distanceToSqr(this.target.getEyePosition(1.0F));
                shouldBreak = hitDist2 + 1e-6 < targetDist2;

                BlockPos targetFeet = this.target.blockPosition();
                BlockPos targetEyes = BlockPos.containing(this.target.getEyePosition(1.0F));

                if (hitBlock.getY() >= targetFeet.getY() && hitBlock.getY() <= targetEyes.getY()) {
                    shouldBreak = false;
                }
            }

            if (shouldBreak) {
                var hitState = world.getBlockState(hitBlock);
                if (!hitState.isAir()) {
                    if (hitState.getDestroySpeed(world, hitBlock) > 0.0F) {
                        world.destroyBlock(hitBlock, true, this.caster);
                    }

                    BlockPos above = hitBlock.above();
                    if (world.getBlockState(above).isAir()) {
                        world.setBlockAndUpdate(above, HerobrineVesselsModBlocks.END_FIRE.get().defaultBlockState());
                    }
                }
            }

            if (world.getBlockState(hitBlock.above()).isAir() && world.getBlockState(hitBlock).isSolidRender(world, hitBlock)) {
                world.setBlockAndUpdate(hitBlock.above(), HerobrineVesselsModBlocks.END_FIRE.get().defaultBlockState());
            }
        } else {
            this.collidePosX = this.endPosX;
            this.collidePosY = this.endPosY;
            this.collidePosZ = this.endPosZ;
            this.blockSide = null;
        }

        List<LivingEntity> entities = world.getEntitiesOfClass(LivingEntity.class, (new AABB(Math.min(this.getX(), this.collidePosX), Math.min(this.getY(), this.collidePosY), Math.min(this.getZ(), this.collidePosZ), Math.max(this.getX(), this.collidePosX), Math.max(this.getY(), this.collidePosY), Math.max(this.getZ(), this.collidePosZ))).inflate(1.0, 1.0, 1.0));

        for (LivingEntity entity : entities) {
            if (entity != this.caster) {
                float pad = entity.getPickRadius() + 0.5F;
                AABB aabb = entity.getBoundingBox().inflate(pad, pad, pad);
                Optional<Vec3> hit = aabb.clip(from, to);
                if (aabb.contains(from)) {
                    result.addEntityHit(entity);
                } else if (hit.isPresent()) {
                    result.addEntityHit(entity);
                }
            }
        }

        return result;
    }

    private void syncStrike() {
        // Store the integer cell separately so the fractional hit stays precise far from spawn.
        BlockPos cell = BlockPos.containing(this.collidePosX, this.collidePosY, this.collidePosZ);
        this.entityData.set(STRIKE_CELL, cell);
        this.entityData.set(STRIKE_OFFSET, new Vector3f((float) (this.collidePosX - cell.getX()),
                (float) (this.collidePosY - cell.getY()), (float) (this.collidePosZ - cell.getZ())));
        this.entityData.set(STRIKE_FACE, this.blockSide == null ? -1 : this.blockSide.get3DDataValue());
    }

    public Vec3 getStrikeEnd() {
        BlockPos cell = this.entityData.get(STRIKE_CELL);
        Vector3f offset = this.entityData.get(STRIKE_OFFSET);
        return Vec3.atLowerCornerOf(cell).add(offset.x, offset.y, offset.z);
    }

    public boolean isRenderable() {
        return (this.target != null && this.target.isAlive()) || this.targetPos != null;
    }

    public void push(@NotNull Entity entityIn) {
    }

    public boolean isPickable() {
        return false;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    private static float wrapRad(float a) {
        float twoPi = (float)(Math.PI * 2.0);
        a = a % twoPi;
        if (a >= Math.PI) a -= twoPi;
        if (a < -Math.PI) a += twoPi;
        return a;
    }

    private static float lerpAngleRad(float a, float b) {
        float diff = wrapRad(b - a);
        return a + diff * (float) 0.85;
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.caster == null || this.caster.isRemoved()) {
                Entity entity = this.level().getEntity(this.getCasterID());
                this.caster = entity instanceof HerobrineDragonEntity dragon ? dragon : null;
            }
            int face = this.entityData.get(STRIKE_FACE);
            if (face >= 0) DragonThunderImpactVfx.touch(this.level(), this.getStrikeEnd(), Direction.from3DDataValue(face));
            return;
        }
        if (!this.on || this.caster == null || !this.caster.isAlive()) {
            this.discard();
            return;
        }
        this.entityData.set(CAST_AGE, this.tickCount);

        Vec3 mouth = this.caster.thunderMouthPos(1.0F);
        this.setPos(mouth.x, mouth.y, mouth.z);

        if (this.level() instanceof ServerLevel serverLevel
                && this.tickCount >= STRIKE_START) {
            Vec3 center = (this.blockSide != null)
                    ? new Vec3(this.collidePosX, this.collidePosY, this.collidePosZ)
                    : (this.targetPos != null ? this.targetPos : this.position());

            ScreenShakeUtil.applyScreenShake(serverLevel, center, 24.0, 4, 6);
            if (this.caster.getSummoner() instanceof Player rider && this.caster.hasPassenger(rider)) {
                center = rider.position();
                ScreenShakeUtil.applyScreenShake(serverLevel, center, 24.0, 4, 6);
            }
        }

        if (this.target != null && this.target.isAlive()) {
            Vec3 from = new Vec3(this.getX(), this.getY(), this.getZ());
            Vec3 to = target.getEyePosition(1.0F);

            this.targetPos = to;

            float targetYaw = yawTowards(from, to);
            float targetPitch = pitchTowards(from, to);

            float interpolatedYaw = lerpAngleRad(this.getYaw(), targetYaw);
            float interpolatedPitch = Mth.lerp(0.85f, this.getPitch(), targetPitch);

            this.setYaw(interpolatedYaw);
            this.setPitch(interpolatedPitch);

        } else {
            Vec3 from = new Vec3(this.getX(), this.getY(), this.getZ());
            Vec3 to = this.targetPos;
            if (to == null) {
                to = new Vec3(this.endPosX, this.endPosY, this.endPosZ);
                this.targetPos = to;
            }

            float targetYaw = yawTowards(from, to);
            float targetPitch = pitchTowards(from, to);

            float interpolatedYaw = Mth.lerp(0.5f, this.getYaw(), targetYaw);
            float interpolatedPitch = Mth.lerp(0.5f, this.getPitch(), targetPitch);

            this.setYaw(interpolatedYaw);
            this.setPitch(interpolatedPitch);

        }

        this.calculateEndPos();

        if (this.isRenderable() && this.getCastAge() >= STRIKE_START) {
            if (!playSound) {
                playSound = true;
                this.playSound(HerobrineVesselsModSounds.THUNDER_BREATH.get(), 5.0F, 1.0F);
            }
            List<LivingEntity> hit = this.raytraceEntities(this.level(), new Vec3(this.getX(), this.getY(), this.getZ()), new Vec3(this.endPosX, this.endPosY, this.endPosZ)).entities;
            this.syncStrike();
            float damage = this.getDamage();
            for (LivingEntity target : hit) {
                target.hurt(damageSources().indirectMagic(this, this.caster.getSummoner()), damage);
                dealEpicFightStaminaDamage(target);
                target.hurtMarked = true;
                target.setDeltaMovement(0.0, 0.0, 0.0);
                target.lerpMotion(0.0, 0.0, 0.0);
            }
        }

        if (this.tickCount > this.getDuration()) {
            this.on = false;
        }

    }

    private void dealEpicFightStaminaDamage(Entity target) {
    }

    public int getCastAge() { return this.level().isClientSide ? this.entityData.get(CAST_AGE) : this.tickCount; }

    static {
        DURATION = SynchedEntityData.defineId(DragonThunderEntity.class, EntityDataSerializers.INT);
        CASTER = SynchedEntityData.defineId(DragonThunderEntity.class, EntityDataSerializers.INT);
    }

    public static class DragonThunderHitResult {
        private BlockHitResult blockHit;
        private final List<LivingEntity> entities = new ArrayList<>();

        public DragonThunderHitResult() {
        }

        public BlockHitResult getBlockHit() {
            return this.blockHit;
        }

        public void setBlockHit(HitResult rayTraceResult) {
            if (rayTraceResult.getType() == Type.BLOCK) {
                this.blockHit = (BlockHitResult) rayTraceResult;
            }
        }

        public void addEntityHit(LivingEntity entity) {
            this.entities.add(entity);
        }
    }
}
