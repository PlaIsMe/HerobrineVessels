package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.herobrine_vessels.potion.GroundStuckMobEffect;
import com.pla.herobrine_vessels.potion.HerobrineMobEffect;
import com.pla.annoyinglib.AnnoyingLib;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class HerobrineVesselsModMobEffects {
    public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, HerobrineVessels.MOD_ID);

    public static final RegistryObject<MobEffect> HEROBRINE = HerobrineVesselsModMobEffects.REGISTRY.register("herobrine", HerobrineMobEffect::new);

    // Keep herobrine_vessels:ground_stuck stable while HerobrineVessels owns its registration.
    public static final DeferredRegister<MobEffect> GROUND_STUCK_REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, HerobrineVessels.MOD_ID);
    public static final RegistryObject<MobEffect> GROUND_STUCK = GROUND_STUCK_REGISTRY.register("ground_stuck", GroundStuckMobEffect::new);
}
