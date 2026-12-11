package com.pla.herobrine_vessels.event;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

/** Old save IDs resolve to the renamed registry entries; no duplicate legacy entities are registered. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class LegacyProjectileRegistryMigration {
    @SubscribeEvent public static void missingMappings(MissingMappingsEvent event) {
        for (var mapping : event.getMappings(ForgeRegistries.Keys.ENTITY_TYPES, HerobrineVessels.MOD_ID)) {
            if (mapping.getKey().getPath().equals("vacuum_slice")) mapping.remap(HerobrineVesselsModEntities.VOID_SLASH.get());
            if (mapping.getKey().getPath().equals("dragon_beam")) mapping.remap(HerobrineVesselsModEntities.DRAGON_THUNDER.get());
            if (mapping.getKey().getPath().equals("dragon_meteorite")) mapping.remap(HerobrineVesselsModEntities.HEROBRINE_METEORITE.get());
        }
        for (var mapping : event.getMappings(ForgeRegistries.Keys.SOUND_EVENTS, HerobrineVessels.MOD_ID)) {
            if (mapping.getKey().getPath().equals("beam_breath")) mapping.remap(HerobrineVesselsModSounds.THUNDER_BREATH.get());
        }
    }
}
