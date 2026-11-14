package com.pla.herobrine_vessels.entity;

import com.pla.herobrine_vessels.util.HerobrineUtil;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import java.util.UUID;

/** Credited bstylia14 spike patterns; temporary effects, never replacement terrain blocks. */
public class VesselSpikeEntity extends Entity {
    private static final EntityDataAccessor<Integer> PATTERN = SynchedEntityData.defineId(VesselSpikeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(VesselSpikeEntity.class, EntityDataSerializers.LONG);
    private UUID owner;
    public VesselSpikeEntity(EntityType<? extends VesselSpikeEntity> type, Level level) {
        super(type, level); noPhysics = true; setNoGravity(true);
    }
    public void begin(HerobrineEntity god, Vec3 at, int pattern, int delay, float yaw) {
        owner = god.getUUID(); entityData.set(PATTERN, pattern == 2 ? 2 : 1);
        entityData.set(START, level().getGameTime() + delay); moveTo(at.x, at.y, at.z, yaw, 0);
    }
    public int pattern() { return entityData.get(PATTERN); }
    public int lifetime() { return pattern() == 1 ? 40 : 50; }
    public float age(float partial) { return level().getGameTime() - entityData.get(START) + partial; }
    public boolean isOwnedBy(HerobrineEntity god) { return god.getUUID().equals(owner); }
    @Override protected void defineSynchedData() { entityData.define(PATTERN, 1); entityData.define(START, 0L); }
    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        Entity caster = owner == null ? null : level.getEntity(owner);
        int age = (int)age(0);
        if (!(caster instanceof HerobrineEntity god) || god.phase() != 1 || age >= lifetime()) { discard(); return; }
        if (age < 0) return;
        if (age == 0) level.playSound(null, blockPosition(), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.5F, .6F);
        // Match original rise windows: cluster at tick six; eruption core at four, wider field at nine.
        if (age < (pattern() == 1 ? 6 : 4) || age >= lifetime() - 6) return;
        double radius = pattern() == 2 && age >= 9 ? 4.5 : 3;
        float damage = pattern() == 1 ? 30 : age < 9 ? 60 : 20;
        AABB field = new AABB(getX()-radius,getY(),getZ()-radius,getX()+radius,getY()+3,getZ()+radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, field,
                e -> e.isAlive() && !HerobrineUtil.isHerobrineFaction(e) && !e.isSpectator()
                        && !(e instanceof Player p && p.isCreative()))) {
            // Normal hurt cooldowns apply, unlike bypassing invulnerability every tick.
            if (target.hurt(damageSources().mobAttack(god), damage)) {
                Vec3 away = target.position().subtract(position()); target.knockback(.6, -away.x, -away.z);
            }
        }
    }
    @Override public boolean isPickable() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) owner=tag.getUUID("Owner");
        entityData.set(PATTERN, tag.getInt("Pattern") == 2 ? 2 : 1); entityData.set(START, tag.getLong("Started"));
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        if(owner!=null) tag.putUUID("Owner",owner); tag.putInt("Pattern",pattern()); tag.putLong("Started",entityData.get(START));
    }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
