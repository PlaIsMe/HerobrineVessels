package com.pla.herobrine_vessels.entity;

import com.pla.annoyinglib.rig.RigStunController;
import com.pla.herobrine_vessels.world.VoidSlashTerrain;
import com.pla.herobrine_vessels.world.VoidMobCut;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class VoidSlashEntity extends Entity {
    public static final int MAX_LIFETIME = 30;
    public static final double MAX_RANGE = 10.0;
    private static final double BLADE_HALF_WIDTH = 4.25, BLADE_HALF_LENGTH = 0.65, BLADE_HALF_THICKNESS = 0.55;
    private double travelled;
    private Vec3 launchOrigin;
    private boolean terrainStarted;

    private final Set<UUID> hitEntities = new HashSet<>();
    private float damage = 10.0F;
    private int sharpnessLevel, fireAspectLevel, flameLevel, knockbackLevel;
    @Nullable private LivingEntity owner;
    @Nullable private UUID ownerUuid;

    public VoidSlashEntity(EntityType<? extends VoidSlashEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvulnerable(true);
        this.refreshDimensions();
    }

    @Override
    public @NotNull EntityDimensions getDimensions(@NotNull Pose pose) {
        return EntityDimensions.scalable((float) (BLADE_HALF_WIDTH * 2.0D), (float) (BLADE_HALF_THICKNESS * 2.0D));
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null && this.ownerUuid != null && this.level() instanceof ServerLevel level) {
            Entity entity = level.getEntity(this.ownerUuid);
            if (entity instanceof LivingEntity living) this.owner = living;
        }
        return this.owner;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
        this.ownerUuid = owner == null ? null : owner.getUUID();
    }

    public void captureWeaponEnchantments(ItemStack weapon) {
        this.sharpnessLevel = weapon.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SHARPNESS, weapon);
        this.fireAspectLevel = weapon.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FIRE_ASPECT, weapon);
        this.flameLevel = weapon.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, weapon);
        this.knockbackLevel = weapon.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(Enchantments.KNOCKBACK, weapon);
    }

    public float getDamage() { return this.damage; }
    public void setDamage(float damage) { this.damage = Math.max(0.0F, damage); }

    public float getRenderAlpha(float partialTicks) {
        return Mth.clamp((float) ((MAX_RANGE - travelled) / 0.75), 0.0F, 1.0F);
    }

    @Override protected void defineSynchedData() {}

    @Override
    public void tick() {
        super.tick();
        if (tickCount == 1 && level() instanceof ServerLevel server) {
            server.playSound(null, getX(), getY(), getZ(), HerobrineVesselsModSounds.LASER_BLAST_2.get(), SoundSource.PLAYERS, 1.6F, 1.0F);
        }
        Vec3 velocity = getDeltaMovement();
        if (velocity.lengthSqr() < 1.0E-7 || travelled >= MAX_RANGE || tickCount > MAX_LIFETIME) {
            if (!level().isClientSide) {
                discard();
            }
            return;
        }
        if (launchOrigin == null) launchOrigin = position();
        Vec3 step = velocity.normalize().scale(Math.min(velocity.length(), MAX_RANGE - travelled));
        updateRotationFromVelocity(step);
        Vec3 start = position(), end = start.add(step);
        if (level() instanceof ServerLevel server) {
            if (!server.hasChunkAt(BlockPos.containing(end))) { discard(); return; }
            if (!terrainStarted && VoidSlashTerrain.touchesTerrain(server, start, end)) {
                terrainStarted = true;
                VoidSlashTerrain.begin(server, launchOrigin, velocity.normalize());
            }
            damageEntitiesAlongPath(start, end, velocity);
        }
        setPos(end);
        travelled += step.length();
    }

    private void updateRotationFromVelocity(Vec3 velocity) {
        double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
        this.setYRot((float) (Mth.atan2(-velocity.x, velocity.z) * Mth.RAD_TO_DEG));
        this.setXRot((float) (Mth.atan2(-velocity.y, horizontal) * Mth.RAD_TO_DEG));
    }

    private void damageEntitiesAlongPath(Vec3 start, Vec3 end, Vec3 velocity) {
        Vec3 segment = end.subtract(start);
        double length = segment.length();
        if (length < 1.0E-7D) return;

        Vec3 bladeForward = segment.scale(1.0D / length);
        Vec3 right = VoidSlashTerrain.right(bladeForward), normal = VoidSlashTerrain.normal(bladeForward);
        Vec3 sweepStart = start.subtract(bladeForward.scale(BLADE_HALF_LENGTH));
        Vec3 sweepEnd = end.add(bladeForward.scale(BLADE_HALF_LENGTH));
        AABB searchBox = new AABB(sweepStart, sweepEnd).inflate(BLADE_HALF_WIDTH + 2.0);
        LivingEntity owner = this.getOwner();

        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, searchBox, entity -> this.canHit(entity, owner))) {
            Vec3 relative = target.getBoundingBox().getCenter().subtract(start);
            double along = relative.dot(bladeForward), lateral = Math.abs(relative.dot(right)), normalDistance = Math.abs(relative.dot(normal));
            double horizontalRadius = target.getBbWidth() * 0.5D, verticalRadius = target.getBbHeight() * 0.5D;
            double normalRadius = (Math.abs(normal.x) + Math.abs(normal.z)) * horizontalRadius + Math.abs(normal.y) * verticalRadius;
            double forwardRadius = (Math.abs(bladeForward.x) + Math.abs(bladeForward.z)) * horizontalRadius + Math.abs(bladeForward.y) * verticalRadius;
            double fromLaunch = target.getBoundingBox().getCenter().subtract(launchOrigin).dot(bladeForward);
            if (fromLaunch < -forwardRadius || fromLaunch > MAX_RANGE + forwardRadius) continue;
            boolean insideLength = along >= -BLADE_HALF_LENGTH - forwardRadius && along <= length + BLADE_HALF_LENGTH + forwardRadius;
            if (insideLength && lateral <= BLADE_HALF_WIDTH + horizontalRadius && normalDistance <= BLADE_HALF_THICKNESS + normalRadius) {
                if (target instanceof Player && !hitsPlayerBody(target.getBoundingBox(), start, end, launchOrigin, bladeForward)) continue;
                this.hurtTarget(target, owner, velocity, 1.0F);
            }
        }
    }

    /** Require the cutting plane to enter the player's body, excluding peripheral head/foot/side grazes. */
    public static boolean hitsPlayerBody(AABB bounds, Vec3 start, Vec3 end, Vec3 origin, Vec3 forward) {
        AABB core = bounds.deflate(bounds.getXsize() * 0.15, bounds.getYsize() * 0.12, bounds.getZsize() * 0.15);
        Vec3 normal = VoidSlashTerrain.normal(forward), side = VoidSlashTerrain.right(forward);
        Vec3 center = core.getCenter(), relative = center.subtract(start);
        double halfX = core.getXsize() / 2, halfY = core.getYsize() / 2, halfZ = core.getZsize() / 2;
        double planeRadius = Math.abs(normal.x) * halfX + Math.abs(normal.y) * halfY + Math.abs(normal.z) * halfZ;
        double sideRadius = Math.abs(side.x) * halfX + Math.abs(side.z) * halfZ;
        double forwardRadius = Math.abs(forward.x) * halfX + Math.abs(forward.y) * halfY + Math.abs(forward.z) * halfZ;
        if (Math.abs(relative.dot(normal)) >= planeRadius || Math.abs(relative.dot(side)) >= BLADE_HALF_WIDTH + sideRadius) return false;
        double along = relative.dot(forward), fromLaunch = center.subtract(origin).dot(forward);
        if (along < -BLADE_HALF_LENGTH - forwardRadius || along > end.distanceTo(start) + BLADE_HALF_LENGTH + forwardRadius
                || fromLaunch < -forwardRadius || fromLaunch > MAX_RANGE + forwardRadius) return false;
        // Do not clamp an out-of-body plane into a cosmetic weapon-only or edge-only horizontal split.
        double cutY = Math.abs(normal.y) > 0.1 ? origin.y -
                ((center.x - origin.x) * normal.x + (center.z - origin.z) * normal.z) / normal.y : start.y;
        return cutY > core.minY && cutY < core.maxY;
    }

    private boolean canHit(LivingEntity target, @Nullable LivingEntity owner) {
        return target.isAlive() && target != owner && !this.hitEntities.contains(target.getUUID()) && (owner == null || !owner.isAlliedTo(target));
    }

    private void hurtTarget(LivingEntity target, @Nullable LivingEntity owner, Vec3 velocity, float multiplier) {
        DamageSource source = owner == null ? this.damageSources().magic() : this.damageSources().mobProjectile(this, owner);
        float sharpness = this.sharpnessLevel > 0 ? this.sharpnessLevel * 0.5F + 0.5F : 0.0F;
        if (!target.hurt(source, (this.damage + sharpness) * multiplier)) {
            return;
        }

        this.hitEntities.add(target.getUUID());
        // Intersect the flight plane with the target's central vertical line, retaining actual strike height.
        Vec3 normal = VoidSlashTerrain.normal(velocity.normalize());
        Vec3 middle = target.getBoundingBox().getCenter();
        double height = Math.abs(normal.y) > 0.1 ? launchOrigin.y -
                ((middle.x - launchOrigin.x) * normal.x + (middle.z - launchOrigin.z) * normal.z) / normal.y : position().y;
        VoidMobCut.begin(target, new Vec3(middle.x, height, middle.z));
        if (this.fireAspectLevel > 0) target.setSecondsOnFire(this.fireAspectLevel * 4);
        else if (this.flameLevel > 0) target.setSecondsOnFire(5);

        Vec3 horizontal = horizontalDirection(velocity);
        if (this.knockbackLevel > 0) target.knockback(this.knockbackLevel * 0.5D, -horizontal.x, -horizontal.z);
        if (target instanceof Mob targetMob && RigStunController.supports(targetMob)) RigStunController.applyStunBack(targetMob);
        if (owner != null) owner.setLastHurtMob(target);
    }

    private static Vec3 horizontalDirection(Vec3 vector) {
        Vec3 horizontal = new Vec3(vector.x, 0.0D, vector.z);
        return horizontal.lengthSqr() < 1.0E-7D ? new Vec3(0.0D, 0.0D, 1.0D) : horizontal.normalize();
    }
    @Override public boolean hurt(@NotNull DamageSource source, float amount) { return false; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isAttackable() { return false; }
    @Override public boolean displayFireAnimation() { return false; }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        this.damage = tag.getFloat("Damage");
        this.sharpnessLevel = tag.getInt("SharpnessLevel");
        this.fireAspectLevel = tag.getInt("FireAspectLevel");
        this.flameLevel = tag.getInt("FlameLevel");
        this.knockbackLevel = tag.getInt("KnockbackLevel");
        if (tag.hasUUID("Owner")) this.ownerUuid = tag.getUUID("Owner");
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        tag.putFloat("Damage", this.damage);
        tag.putInt("SharpnessLevel", this.sharpnessLevel);
        tag.putInt("FireAspectLevel", this.fireAspectLevel);
        tag.putInt("FlameLevel", this.flameLevel);
        tag.putInt("KnockbackLevel", this.knockbackLevel);
        if (this.ownerUuid != null) tag.putUUID("Owner", this.ownerUuid);
    }

    @Override public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
