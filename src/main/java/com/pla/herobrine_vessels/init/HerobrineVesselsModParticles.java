package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.particle.EnderParticle;
import com.pla.herobrine_vessels.client.particle.FullCowlParticle;
import com.pla.herobrine_vessels.client.particle.GlowingEyesParticle;
import com.pla.herobrine_vessels.client.particle.LightParticle;
import com.pla.herobrine_vessels.client.particle.MeteoriteTrailParticle;
import com.pla.herobrine_vessels.client.particle.PeParticle;

import com.pla.annoyinglib.client.particle.*;
import com.pla.annoyinglib.client.particle.smoke_wave.SmokeWaveParticle;
import net.minecraft.client.particle.SmokeParticle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class HerobrineVesselsModParticles {

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {

        event.registerSpriteSet(HerobrineVesselsModParticleTypes.PE.get(), PeParticle::provider);
        event.registerSpriteSet(HerobrineVesselsModParticleTypes.GLOWINGEYES.get(), GlowingEyesParticle::provider);
        event.registerSpriteSet(HerobrineVesselsModParticleTypes.LIGHT.get(), LightParticle::provider);
        event.registerSpriteSet(HerobrineVesselsModParticleTypes.ENDER.get(), EnderParticle::provider);
        event.registerSpriteSet(HerobrineVesselsModParticleTypes.NULL.get(), SmokeParticle.Provider::new);
        event.registerSpriteSet(HerobrineVesselsModParticleTypes.FULL_COWL.get(), FullCowlParticle::provider);
        event.registerSpriteSet(HerobrineVesselsModParticleTypes.METEORITE_TRAIL.get(), MeteoriteTrailParticle::provider);

    }
}