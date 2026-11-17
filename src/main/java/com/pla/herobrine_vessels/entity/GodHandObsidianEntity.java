package com.pla.herobrine_vessels.entity;

import com.pla.annoyinglib.entity.BlockProjectileEntity;
import com.pla.annoyinglib.util.CommonUtil;
import com.pla.annoyinglib.init.AnnoyingLibModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.Direction;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigColliderAnchor;
import com.pla.annoyinglib.rig.pose.RigPoseSampler;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.util.CapeCombat;
import com.pla.herobrine_vessels.util.HerobrineUtil;
import com.pla.herobrine_vessels.world.HerobrineCape;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;
import java.util.*;

/** Two hands share one authored cast, but each pillar locks its own target and origin. */
public final class GodHandObsidianEntity extends Entity {
    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(GodHandObsidianEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(GodHandObsidianEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> START = SynchedEntityData.defineId(GodHandObsidianEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> END = SynchedEntityData.defineId(GodHandObsidianEntity.class, EntityDataSerializers.VECTOR3);
    private UUID owner, target;
    private boolean left, groundSlam;
    private int duration;
    private final Set<UUID> struck = new HashSet<>();
    public GodHandObsidianEntity(EntityType<? extends GodHandObsidianEntity> type, Level level) { super(type, level); noPhysics = true; setNoGravity(true); }
    public void begin(HerobrineEntity god, LivingEntity victim, boolean left, int mode, int duration) {
        owner = god.getUUID(); target = victim == null ? null : victim.getUUID(); this.left = left; this.duration = duration;
        entityData.set(MODE, mode); entityData.set(START, 18 + god.getRandom().nextInt(5)); setPos(hand(god, 0));
    }
    public boolean ownedBy(HerobrineEntity god) { return god.getUUID().equals(owner); }
    public int mode() { return entityData.get(MODE); }
    public boolean isPillar() { return mode() == 1 || mode() == 3; }
    public void beginCape(ServerPlayer player) {
        owner = player.getUUID();
        entityData.set(MODE, 3); entityData.set(START, 6);
        setPos(playerHand(player));
    }
    private Vec3 playerHand(ServerPlayer player) {
        double yaw = Math.toRadians(player.getYRot());
        Vec3 side = new Vec3(Math.cos(yaw), 0, Math.sin(yaw)).scale(player.getMainArm() == HumanoidArm.LEFT ? .35 : -.35);
        return player.getEyePosition().add(0, -.35, 0).add(side).add(player.getLookAngle().scale(.8));
    }
    public float age(float partial) { return entityData.get(AGE) + partial; }
    public Vec3 end() { Vector3f p = entityData.get(END); return new Vec3(p.x, p.y, p.z); }
    public float extension(float partial) {
        float elapsed = age(partial) - entityData.get(START);
        if (!isPillar() || elapsed < 0) return 0;
        return Math.max(0, Math.min(1, Math.min(elapsed / 3, (10 - elapsed) / 3)));
    }
    private Vec3 hand(HerobrineEntity god, int tick) {
        return RigPoseSampler.sample(god, RigAnimationId.HEROBRINE_GOD_SWING_HANDS, Math.min(52, tick),
                left ? RigColliderAnchor.LEFT_TOOL : RigColliderAnchor.RIGHT_TOOL).origin().add(0, .4, 0);
    }
    @Override protected void defineSynchedData() { entityData.define(MODE, 0); entityData.define(AGE, 0); entityData.define(START, 18); entityData.define(END, new Vector3f()); }
    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        Entity entity = owner == null ? null : level.getEntity(owner);
        if (mode() == 3) {
            if (!(entity instanceof ServerPlayer player) || !HerobrineCape.maintainingPillars(player)) { discard(); return; }
            tickCape(level, player);
            return;
        }
        if (!(entity instanceof HerobrineEntity god) || !god.isAlive() || god.isRemoved() || tickCount >= duration
                || god.phase() != (mode() == 2 ? 2 : 1)
                || mode() != 2 && RigAnimationController.getActiveAnimationId(god) != RigAnimationId.HEROBRINE_GOD_SWING_HANDS) { discard(); return; }
        entityData.set(AGE, tickCount);
        int thrustAge = tickCount - entityData.get(START);
        LivingEntity victim = target != null && level.getEntity(target) instanceof LivingEntity living && living.isAlive() ? living : null;
        if (mode() != 1 || thrustAge <= 0 || thrustAge >= 10) setPos(hand(god, tickCount));
        if (mode() == 0 && tickCount >= 12 && tickCount <= 35 && victim != null)
            fireMachineGun(level, god, victim);
        if (mode() == 1 && thrustAge == 0) {
            playThrustSound(level);
            Vec3 aim = victim == null ? position().add(god.getLookAngle().scale(12)) : victim.getBoundingBox().getCenter();
            Vec3 delta = aim.subtract(position()); aim = position().add(delta.normalize().scale(Math.min(28, delta.length() + 1)));
            BlockHitResult hit = level.clip(new ClipContext(position(), aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, god));
            if (hit.getType() != HitResult.Type.MISS) aim = hit.getLocation();
            entityData.set(END, aim.toVector3f());
        }
        if (mode() == 1 && thrustAge >= 1 && thrustAge <= 7) {
            strike(level, god, damageSources().mobAttack(god));
        }
    }
    private void fireMachineGun(ServerLevel level, HerobrineEntity god, LivingEntity victim) {
        // Shadow's five-shot-per-tick chain, split into two stronger hand-mounted streams.
        Vec3 aim = HerobrineUtil.getProjectilePortalAim(god, victim);
        if (aim == null) aim = victim.getBoundingBox().getCenter();
        Vec3 direction = aim.subtract(position()).normalize();
        Vec3 side = direction.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < .001) side = new Vec3(1, 0, 0);
        else side = side.normalize();
        Vec3 up = side.cross(direction).normalize();
        for (int i = 0; i < 3; i++) {
            Vec3 origin = position().add(direction.scale(.5 + i * .65))
                    .add(side.scale((random.nextDouble() - .5) * .8))
                    .add(up.scale((random.nextDouble() - .5) * .6));
            // Do not create the forward parts of the chain through a nearby wall.
            if (level.clip(new ClipContext(position(), origin, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, god)).getType() != HitResult.Type.MISS) break;
            BlockProjectileEntity projectile = new BlockProjectileEntity(level, god,
                    HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_BLOCK.get().defaultBlockState());
            projectile.setPos(origin);
            projectile.setDeltaMovement(direction.scale(3));
            level.addFreshEntity(projectile);
        }
        if (tickCount % 4 == 0)
            level.playSound(null, getX(), getY(), getZ(), AnnoyingLibModSounds.OB_PLACE.get(),
                    SoundSource.HOSTILE, .55F, .85F + random.nextFloat() * .2F);
    }

    private void tickCape(ServerLevel level, ServerPlayer player) {
        // Lock the main-hand pillar's origin and aim until its thrust has retracted.
        int cycle = (tickCount - 1) % 20;
        entityData.set(AGE, cycle);
        int thrustAge = cycle - entityData.get(START);
        if (cycle == 0) { struck.clear(); groundSlam = false; }
        if (thrustAge <= 0 || thrustAge >= 10) setPos(playerHand(player));
        if (thrustAge == 0) {
            playThrustSound(level);
            Vec3 aim = player.getEyePosition().add(player.getLookAngle().scale(24));
            Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
            LivingEntity enemy = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(24),
                    e -> player.distanceToSqr(e) <= 24*24 && CapeCombat.canHit(player, e) && player.hasLineOfSight(e)
                            && (e instanceof Enemy || HerobrineUtil.isHerobrineFaction(e)
                            || e instanceof Mob mob && mob.getTarget() == player
                            || e == player.getLastHurtMob() || e == player.getLastHurtByMob()
                            || e.getBoundingBox().inflate(.15).clip(eye, eye.add(look.scale(24))).isPresent()))
                    .stream().max(Comparator.comparingDouble(e ->
                            e.getBoundingBox().getCenter().subtract(eye).normalize().dot(look)*2-player.distanceTo(e)/24D)).orElse(null);
            if (enemy != null) aim = enemy.getBoundingBox().getCenter();
            var sight = level.clip(new ClipContext(player.getEyePosition(), aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (sight.getType() != HitResult.Type.MISS) aim = sight.getLocation();
            var hit = level.clip(new ClipContext(position(), aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (hit.getType() != HitResult.Type.MISS) aim = hit.getLocation();
            entityData.set(END, aim.toVector3f());
            player.swing(InteractionHand.MAIN_HAND, true);
        }
        if (thrustAge >= 1 && thrustAge <= 7) strike(level, player, damageSources().playerAttack(player));
    }
    private void playThrustSound(ServerLevel level) {
        level.playSound(null, getX(), getY(), getZ(), AnnoyingLibModSounds.OB_PLACE.get(),
                mode() == 3 ? SoundSource.PLAYERS : SoundSource.HOSTILE, .8F, .9F + random.nextFloat() * .2F);
    }
    private void strike(ServerLevel level, LivingEntity caster, DamageSource source) {
        Vec3 tip = position().lerp(end(), extension(0));
        // Recheck the ray during extension so a newly placed wall can stop the attack.
        var wall = level.clip(new ClipContext(position(), tip.add(tip.subtract(position()).normalize().scale(.03)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        if (wall.getType() != HitResult.Type.MISS) {
            tip = wall.getLocation();
            if (!groundSlam && wall.getDirection() == Direction.UP) {
                groundSlam = true;
                CommonUtil.spawnGroundSlamFracture(caster, level, tip, 1.5, 12, .2, 1.5);
            }
        }
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(position(), tip).inflate(.65),
                e -> CapeCombat.canHit(caster, e) && !struck.contains(e.getUUID()))) {
            if (hit.getBoundingBox().inflate(.4).clip(position(), tip).isPresent() || hit.getBoundingBox().inflate(.4).contains(position())) {
                struck.add(hit.getUUID());
                if (hit.hurt(source, 16)) {
                    Vec3 direction = tip.subtract(position()).normalize(); hit.push(direction.x * .7, .2, direction.z * .7);
                }
            }
        }
    }
    @Override public boolean saveAsPassenger(CompoundTag tag) { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
