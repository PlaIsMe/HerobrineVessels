package com.pla.herobrine_vessels.client.engine;

import com.pla.annoyinglib.init.AnnoyingLibModParticleTypes;
import com.pla.herobrine_vessels.client.animation.ObsidianArmorClientAnimationState;
import com.pla.herobrine_vessels.event.NoVfxPortalEvent;
import com.pla.herobrine_vessels.init.HerobrineVesselsModParticleTypes;
import com.pla.herobrine_vessels.network.ClientboundHerobrinePortalFx;
import com.pla.herobrine_vessels.network.ClientboundHerobrineAssistanceFx;
import com.pla.herobrine_vessels.network.ClientboundEnderAegisSparkFx;
import com.pla.herobrine_vessels.network.ClientboundEliteHerobrineFx;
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

    public static void handleHerobrinePortalFx(ClientboundHerobrinePortalFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        NoVfxPortalEvent.spawn(msg.from(), 60);
    }

    public static void handleHerobrineAssistanceFx(ClientboundHerobrineAssistanceFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        NoVfxPortalEvent.spawn(msg.from(), 60);
    }

    public static void handleEnderAegisSparkFx(ClientboundEnderAegisSparkFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        RandomSource rand = level.getRandom();
        for (int i = 0; i < 300; i++) {
            Vec3 velocity = randomUnit(rand).scale(0.02D + rand.nextDouble() * 0.20D);
            spawnParticle(level, AnnoyingLibModParticleTypes.SPARK.get(), msg.to(), velocity);
        }
    }

    public static void handleEliteHerobrineFx(ClientboundEliteHerobrineFx msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        RandomSource rand = level.getRandom();
        spawnSpreadParticle(level,HerobrineVesselsModParticleTypes.PE.get(),msg.pos(),rand,0.4D,1.1D,0.4D,0.0D);
        if (msg.extraParticle()) {
            spawnSpreadParticle(level,HerobrineVesselsModParticleTypes.PE.get(),msg.pos(),rand,0.45D,1.5D,0.3D,0.0D);
        }
    }

    public static void handleObsidianArmorAnimation(ClientboundObsidianArmorAnimation msg) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        Entity entity = level.getEntity(msg.entityId());
        if (entity instanceof net.minecraft.world.entity.LivingEntity living) ObsidianArmorClientAnimationState.start(msg.entityId(), living.getUUID(), msg.animationId(), msg.durationTicks());
    }
}
