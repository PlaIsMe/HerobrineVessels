package com.pla.herobrine_vessels.entity;

import com.pla.herobrine_vessels.util.CapeCombat;
import com.pla.annoyinglib.util.CommonUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.UUID;

/** A short-lived apparition. Its location is the planted foot, not its model root. */
public class VesselColossusEntity extends Entity {
    public static final int IMPACT_TICK = 20;
    public static final int LIFETIME = 50;
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(VesselColossusEntity.class, EntityDataSerializers.LONG);
    private UUID owner;
    private boolean struck;

    public VesselColossusEntity(EntityType<? extends VesselColossusEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public void begin(LivingEntity god, Vec3 impact) {
        owner = god.getUUID();
        entityData.set(START, level().getGameTime());
        moveTo(impact.x, impact.y, impact.z, god.getYRot(), 0);
    }

    public boolean isOwnedBy(LivingEntity god) { return god.getUUID().equals(owner); }
    public float age(float partialTick) { return Math.max(0, level().getGameTime() - entityData.get(START)) + partialTick; }
    @Override protected void defineSynchedData() { entityData.define(START, 0L); }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        Entity caster = owner == null ? null : level.getEntity(owner);
        if (!(caster instanceof LivingEntity god) || !CapeCombat.active(god) || age(0) >= LIFETIME) { discard(); return; }
        if (!struck && age(0) >= IMPACT_TICK) {
            struck = true;
            CommonUtil.spawnGroundSlamFracture(god, level, position(), 5.5, 60, .8, 6);
            level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3, .65F);
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6, 3, 6),
                    e -> CapeCombat.canHit(god, e))) {
                if (victim.position().multiply(1, 0, 1).distanceToSqr(position().multiply(1, 0, 1)) > 36) continue;
                if (victim.hurt(damageSources().mobAttack(god), 28)) {
                    Vec3 away = victim.position().subtract(position());
                    victim.knockback(1.5, -away.x, -away.z);
                }
            }
        }
    }

    @Override public boolean isPickable() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 192 * 192; }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
        entityData.set(START, tag.getLong("Started")); struck = tag.getBoolean("Struck");
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putLong("Started", entityData.get(START)); tag.putBoolean("Struck", struck);
    }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
