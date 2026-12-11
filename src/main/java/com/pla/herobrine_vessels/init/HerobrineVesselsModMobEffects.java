package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.herobrine_vessels.potion.GroundStuckMobEffect;
import com.pla.herobrine_vessels.potion.HerobrineMobEffect;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class HerobrineVesselsModMobEffects {
    public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, HerobrineVessels.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> HEROBRINE = HerobrineVesselsModMobEffects.REGISTRY.register("herobrine", HerobrineMobEffect::new);

    // Keep herobrine_vessels:ground_stuck stable while HerobrineVessels owns its registration.
    public static final DeferredRegister<MobEffect> GROUND_STUCK_REGISTRY = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, HerobrineVessels.MOD_ID);
    public static final DeferredHolder<MobEffect, MobEffect> GROUND_STUCK = GROUND_STUCK_REGISTRY.register("ground_stuck", GroundStuckMobEffect::new);
}
