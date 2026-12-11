package com.pla.herobrine_vessels.event;

import net.minecraft.resources.ResourceLocation;


import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;

/** Old save IDs resolve to the renamed registry entries; no duplicate legacy entities are registered. */
public final class LegacyProjectileRegistryMigration {
    public static void register() {
        HerobrineVesselsModEntities.REGISTRY.addAlias(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "vacuum_slice"), ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "void_slash"));
        HerobrineVesselsModEntities.REGISTRY.addAlias(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "dragon_beam"), ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "dragon_thunder"));
        HerobrineVesselsModEntities.REGISTRY.addAlias(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "dragon_meteorite"), ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "herobrine_meteorite"));
        HerobrineVesselsModSounds.SOUNDS.addAlias(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "beam_breath"), ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "thunder_breath"));
    }
}
