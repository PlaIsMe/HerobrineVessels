package com.pla.herobrine_vessels.entity;

import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.herobrine_vessels.world.RealmProgression;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

/** A harmless sighting of God, without his combat state, singleton slot or force-tick contract. */
public final class HerobrineWatcherEntity extends PathfinderMob {
    private UUID watchedPlayer;
    private int spottedAt = -1;

    public HerobrineWatcherEntity(EntityType<? extends HerobrineWatcherEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setNoAi(true); setNoGravity(true); setInvulnerable(true); setSilent(true); noPhysics = true;
    }

    @Override protected void registerGoals() {}
    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.MOVEMENT_SPEED, 0);
    }
    public void watch(ServerPlayer player) { watchedPlayer = player.getUUID(); face(player); }

    private void face(ServerPlayer player) {
        Vec3 to = player.getEyePosition().subtract(getEyePosition());
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
        setYRot(yaw); setYHeadRot(yaw); yBodyRot = yaw;
        setXRot((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
    }

    public static boolean clearView(ServerPlayer player, Vec3 point) {
        return player.level().clip(new ClipContext(player.getEyePosition(), point,
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }

    public static boolean lookingAt(ServerPlayer player, Vec3 point, double cosine) {
        Vec3 to = point.subtract(player.getEyePosition());
        return to.lengthSqr() < 96 * 96 && to.lengthSqr() > .01
                && player.getLookAngle().dot(to.normalize()) >= cosine && clearView(player, point);
    }

    @Override public void tick() {
        setDeltaMovement(Vec3.ZERO); setNoGravity(true); noPhysics = true;
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        ServerPlayer player = watchedPlayer == null ? null : level.getServer().getPlayerList().getPlayer(watchedPlayer);
        RealmProgression progression = RealmProgression.get(level.getServer());
        if (player == null || !player.isAlive() || player.isSpectator() || player.level() != level
                || distanceToSqr(player) > 96 * 96 || !isAlive() || tickCount >= 900
                || !progression.canSpawnGod() || progression.battleActive()) { discard(); return; }
        face(player);
        if (tickCount == 1) RigAnimationController.playHeldPose(this, RigAnimationId.GOD_IDLE);
        if (spottedAt < 0) {
            for (ServerPlayer observer : level.players()) {
                if (observer.isAlive() && !observer.isSpectator()
                        && (lookingAt(observer, getEyePosition(), .978)
                            || lookingAt(observer, position().add(0, .9, 0), .978))) {
                    spottedAt = tickCount; break;
                }
            }
        }
        // Latch the first sighting: looking away must not reset the disappearance timer.
        if (spottedAt >= 0 && tickCount >= Math.max(20, spottedAt + 20)) discard();
    }

    @Override public boolean hurt(DamageSource source, float amount) { if (!level().isClientSide) discard(); return false; }
    @Override public void die(DamageSource source) { discard(); }
    @Override public void kill() { discard(); }
    @Override public boolean isPushable() { return false; }
    // Keep vanilla unload eligibility; only suppress saving this temporary sighting.
    @Override public boolean saveAsPassenger(CompoundTag tag) { return false; }
}
