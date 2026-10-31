package com.pla.herobrine_vessels.util;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.compat.emmiterinfo.DragonBeamParticleEmitterInfo;
import com.pla.herobrine_vessels.compat.emmiterinfo.TeleportPortalParticleEmitterInfo;
import com.pla.herobrine_vessels.entity.HerobrineDragonEntity;
import mod.chloeprime.aaaparticles.api.common.AAALevel;
import mod.chloeprime.aaaparticles.api.common.ParticleEmitterInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class AAAParticlesUtil {
    private AAAParticlesUtil() {}

    public static void sendDragonBeam(Vec3 from, Vec3 to, Level level, HerobrineDragonEntity caster, LivingEntity target) {
        new DragonBeamParticleEmitterInfo(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "dragon_beam"))
                .fromTo(from, to, DragonBeamParticleEmitterInfo.ForwardAxis.PLUS_Z, 0f)
                .follow(caster, target, 120, DragonBeamParticleEmitterInfo.ForwardAxis.PLUS_Z, 0f)
                .spawnInWorld(level, null);
    }

    public static void sendDragonBeamHit(Level level, BlockPos hitBlock) {
        AAALevel.addParticle(level, false,
                new ParticleEmitterInfo(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "dragon_beam_hit"))
                        .clone()
                        .position(hitBlock.getX(), hitBlock.getY(), hitBlock.getZ()));
    }

    public static void sendHerobrinePortal(Level level, double x, double y, double z) {
        AAALevel.addParticle(level, false,
                new ParticleEmitterInfo(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "herobrine_portal"))
                        .clone()
                        .position(x, y, z));
    }

    public static void sendHerobrineAssistance(Level level, double x, double y, double z) {
        AAALevel.addParticle(level, false,
                new ParticleEmitterInfo(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "requesting_assistance"))
                        .clone()
                        .position(x, y, z));
    }

    public static boolean sendTeleportPortal(Level level, Vec3 pos, Vec3 normal) {
        if (level == null || pos == null || !level.isClientSide()) {
            return false;
        }

        new TeleportPortalParticleEmitterInfo(
                ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "teleport_portal"))
                .atPortal(pos, normal, TeleportPortalParticleEmitterInfo.ForwardAxis.PLUS_Z, 0.0F)
                .spawnInWorld(level, Minecraft.getInstance().player);
        return true;
    }
}
