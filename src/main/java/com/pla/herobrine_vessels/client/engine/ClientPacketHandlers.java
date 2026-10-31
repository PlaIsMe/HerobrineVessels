package com.pla.herobrine_vessels.client.engine;

import com.pla.herobrine_vessels.client.engine.ClientVfxRouter;
import com.pla.annoyinglib.compat.photon.PhotonClientFxUtil;
import com.pla.herobrine_vessels.config.AnnoyingVillagersClientConfig.VfxEffect;
import com.pla.annoyinglib.init.AnnoyingLibModParticleTypes;
import com.pla.herobrine_vessels.util.AAAParticlesUtil;
import com.pla.herobrine_vessels.client.animation.ObsidianArmorClientAnimationState;
import com.pla.herobrine_vessels.event.NoVfxPortalEvent;
import com.pla.herobrine_vessels.init.HerobrineVesselsModParticleTypes;
import com.pla.herobrine_vessels.network.ClientboundHerobrinePortalFx;
import com.pla.herobrine_vessels.network.ClientboundHerobrineAssistanceFx;
import com.pla.herobrine_vessels.network.ClientboundEnderAegisSparkFx;
import com.pla.herobrine_vessels.network.ClientboundEliteHerobrineFx;
import com.pla.herobrine_vessels.network.ClientboundTeleportPortalFx;
import com.pla.herobrine_vessels.network.ClientboundObsidianArmorAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientPacketHandlers {
    private ClientPacketHandlers() {}

    private static Vec3 randomUnit(RandomSource rand) {
        double z = rand.nextDouble() * 2.0 - 1.0;
        double a = rand.nextDouble() * Math.PI * 2.0;
        double r = Math.sqrt(Math.max(0.0, 1.0 - z * z));
        return new Vec3(r * Math.cos(a), z, r * Math.sin(a));
    }

    private static void spawnParticle(Level level, ParticleOptions particle, Vec3 pos, Vec3 velocity) {
        level.addParticle(particle, true, pos.x, pos.y, pos.z, velocity.x, velocity.y, velocity.z);
    }

    private static void spawnSpreadParticle(Level level, ParticleOptions particle, Vec3 center, RandomSource rand,
                                            double xOffset, double yOffset, double zOffset, double speed) {
        Vec3 pos = center.add(
                (rand.nextDouble() * 2.0D - 1.0D) * xOffset,
                (rand.nextDouble() * 2.0D - 1.0D) * yOffset,
                (rand.nextDouble() * 2.0D - 1.0D) * zOffset);
        Vec3 velocity = speed == 0.0D ? Vec3.ZERO : randomUnit(rand).scale(speed);
        spawnParticle(level, particle, pos, velocity);
    }

    private static Vec3 randomRaisedSpread(Vec3 center, RandomSource rand,
                                           double xOffset, double minYOffset, double maxYOffset, double zOffset) {
        return center.add(
                (rand.nextDouble() * 2.0D - 1.0D) * xOffset,
                minYOffset + rand.nextDouble() * Math.max(0.0D, maxYOffset - minYOffset),
                (rand.nextDouble() * 2.0D - 1.0D) * zOffset);
    }

    private static String pulseKey(String prefix, int entityId, int tickCount, String suffix) {
        return prefix + ":" + entityId + ":" + tickCount + suffix;
    }

    private static boolean followPhotonEntity(Level level, String effectPath, String key, Entity entity,
                                              Vec3 offset, int lifetimeTicks) {
        if (entity == null || entity.isRemoved()) {
            return false;
        }

        Vec3 fixedOffset = offset == null ? Vec3.ZERO : offset;
        return PhotonClientFxUtil.followPosition(key, level, effectPath,
                () -> entity.isRemoved() ? null : entity.position().add(fixedOffset), lifetimeTicks);
    }

    public static void handleHerobrinePortalFx(ClientboundHerobrinePortalFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        ClientVfxRouter.run(
                VfxEffect.HEROBRINE_PORTAL,
                () -> PhotonClientFxUtil.spawnAt(level, "normalsummoning", msg.from().add(0.0D, 1.0D, 0.0D)),
                () -> {
                    AAAParticlesUtil.sendHerobrinePortal(level, msg.from().x, msg.from().y, msg.from().z);
                    return true;
                },
                () -> NoVfxPortalEvent.spawn(msg.from(), 60));
    }

    public static void handleHerobrineAssistanceFx(ClientboundHerobrineAssistanceFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        ClientVfxRouter.run(
                VfxEffect.HEROBRINE_ASSISTANCE,
                () -> PhotonClientFxUtil.spawnAt(level, "requestingassistance",  msg.from().add(0.0D, 1.0D, 0.0D)),
                () -> {
                    AAAParticlesUtil.sendHerobrineAssistance(level, msg.from().x, msg.from().y, msg.from().z);
                    return true;
                },
                () -> NoVfxPortalEvent.spawn(msg.from(), 60));
    }

    public static void handleEnderAegisSparkFx(ClientboundEnderAegisSparkFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        ClientVfxRouter.run(
                VfxEffect.ENDER_AEGIS_SPARK,
                () -> PhotonClientFxUtil.spawnDirectional(level, "aegissparks", msg.from(), msg.to(), false),
                () -> {
                    RandomSource rand = level.getRandom();
                    for (int i = 0; i < 300; i++) {
                        Vec3 velocity = randomUnit(rand).scale(0.02D + rand.nextDouble() * 0.20D);
                        spawnParticle(level, AnnoyingLibModParticleTypes.SPARK.get(), msg.to(), velocity);
                    }
                });
    }

    public static void handleEliteHerobrineFx(ClientboundEliteHerobrineFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        RandomSource rand = level.getRandom();
        spawnSpreadParticle(level,HerobrineVesselsModParticleTypes.PE.get(),msg.pos(),rand,0.4D,1.1D,0.4D,0.0D);
        if (msg.extraParticle()) {
            spawnSpreadParticle(level,HerobrineVesselsModParticleTypes.PE.get(),msg.pos(),rand,0.45D,1.5D,0.3D,0.0D);
        }

        ClientVfxRouter.run(
                VfxEffect.ELITE_HEROBRINE,
                () -> {
                    if (!PhotonClientFxUtil.isLoaded()) {
                        return false;
                    }
                    if (msg.tickCount() % 5 != 0) {
                        return true;
                    }

                    Entity entity = level.getEntity(msg.entityId());
                    Vec3 mainOffset = randomRaisedSpread(Vec3.ZERO, rand, 0.4D, 0.65D, 1.6D, 0.4D);
                    boolean handled = followPhotonEntity(level, "reaverlightning",
                            pulseKey("elite-herobrine", msg.entityId(), msg.tickCount(), ":main"),
                            entity, mainOffset, 22);
                    if (!handled) {
                        handled = PhotonClientFxUtil.spawnAt(level, "reaverlightning", msg.pos().add(mainOffset));
                    }

                    if (msg.extraParticle()) {
                        Vec3 extraOffset = randomRaisedSpread(Vec3.ZERO, rand, 0.45D, 0.75D, 2.0D, 0.3D);
                        boolean extraHandled = followPhotonEntity(level, "reaverlightning",
                                pulseKey("elite-herobrine", msg.entityId(), msg.tickCount(), ":extra"),
                                entity, extraOffset, 22);
                        if (!extraHandled) {
                            extraHandled = PhotonClientFxUtil.spawnAt(level, "reaverlightning", msg.pos().add(extraOffset));
                        }

                        handled = handled || extraHandled;
                    }

                    return handled;
                },
                () -> {
                });
    }

    public static void handleTeleportPortalFx(ClientboundTeleportPortalFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        ClientVfxRouter.run(
                VfxEffect.TELEPORT_PORTAL,
                () -> PhotonClientFxUtil.spawnPortal(level, "snakeportal", msg.pos(), msg.normal()),
                () -> AAAParticlesUtil.sendTeleportPortal(level, msg.pos(), msg.normal()),
                () -> {
                });
    }

    public static void handleObsidianArmorAnimation(ClientboundObsidianArmorAnimation msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        Entity entity = level.getEntity(msg.entityId());
        if (entity instanceof net.minecraft.world.entity.LivingEntity living) ObsidianArmorClientAnimationState.start(msg.entityId(), living.getUUID(), msg.animationId(), msg.durationTicks());
    }
}
