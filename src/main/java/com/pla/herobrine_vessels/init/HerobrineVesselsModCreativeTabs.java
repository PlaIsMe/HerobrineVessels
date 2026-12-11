package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class HerobrineVesselsModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HerobrineVessels.MOD_ID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> HV_TAB = CREATIVE_MODE_TABS.register("herobrine_vessels_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(HerobrineVesselsModItems.HEROBRINE_CLONE_SPAWN_EGG.get()))
                    .title(Component.translatable("itemGroup.herobrine_vessels"))
                    .displayItems((pParameters, pOutput) -> {
                        pOutput.accept(HerobrineVesselsModItems.HEROBRINE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.HEROBRINE_7_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.HEROBRINE_CLONE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.SHADOW_HEROBRINE_CLONE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.ARMORED_HEROBRINE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.TRANSPORTER_HEROBRINE_CLONE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.HEROBRINE_GREG_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.LOW_HEROBRINE_CLONE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.LOW_SHADOW_HEROBRINE_CLONE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.NULL_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.DARK_HEROBRINE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.GLAIVE_HEROBRINE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.REAPER_HEROBRINE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.SWORDSMAN_HEROBRINE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.SLEDGEHAMMER_HEROBRINE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.AEGIS_HEROBRINE_SPAWN_EGG.get());
                        pOutput.accept(HerobrineVesselsModItems.HEROBRINE_CAPE.get());
                        pOutput.accept(HerobrineVesselsModItems.RITUAL_FLINT_AND_STEEL.get());
                        pOutput.accept(HerobrineVesselsModItems.TRANSPORTER_FRAGMENT.get());
                        pOutput.accept(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER_HILT.get());
                        pOutput.accept(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER_FRAGMENT.get());
                        pOutput.accept(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER_BLADE.get());
                        pOutput.accept(HerobrineVesselsModItems.ENCHANTED_ENDER_PEARL.get());
                        pOutput.accept(HerobrineVesselsModItems.HEROBRINE_ENDER_EYE.get());
                        pOutput.accept(HerobrineVesselsModItems.SHADOW_OBSIDIAN_PILLAR.get());
                        pOutput.accept(HerobrineVesselsModItems.SHADOW_OBSIDIAN_SWORD.get());
                        pOutput.accept(HerobrineVesselsModItems.SHADOW_OBSIDIAN_WEAPON.get());
                        pOutput.accept(HerobrineVesselsModItems.OBSIDIAN_WEAPON.get());
                        pOutput.accept(HerobrineVesselsModItems.BEDROCK_WEAPON.get());
                        pOutput.accept(HerobrineVesselsModItems.ENDER_GLAIVE.get());
                        pOutput.accept(HerobrineVesselsModItems.ENDER_SLAYER_SCYTHE.get());
                        pOutput.accept(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER.get());
                        pOutput.accept(HerobrineVesselsModItems.OBSIDIAN_SLEDGEHAMMER.get());
                        pOutput.accept(HerobrineVesselsModItems.ENDER_AEGIS.get());
                        pOutput.accept(HerobrineVesselsModItems.NULL_WEAPON.get());
//                        pOutput.accept(HerobrineVesselsModItems.WARDEN_AXE.get());
                        pOutput.accept(HerobrineVesselsModItems.NULL_SWORD.get());
                        pOutput.accept(HerobrineVesselsModItems.NULL_AXE.get());
                        pOutput.accept(HerobrineVesselsModItems.NULL_PICKAXE.get());
                        pOutput.accept(HerobrineVesselsModItems.NULL_SHOVEL.get());
                        pOutput.accept(HerobrineVesselsModItems.NULL_HOE.get());
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        pOutput.accept(HerobrineVesselsModItems.HEROBRINE_OBSIDIAN_DIAMOND_HELMET.get());
                        pOutput.accept(HerobrineVesselsModItems.HEROBRINE_OBSIDIAN_DIAMOND_CHESTPLATE.get());
                        pOutput.accept(HerobrineVesselsModItems.BROKEN_DIAMOND_HELMET.get());
                        pOutput.accept(HerobrineVesselsModItems.BROKEN_DIAMOND_CHESTPLATE.get());
                        pOutput.accept(HerobrineVesselsModItems.BROKEN_DIAMOND_LEGGINGS.get());
                        pOutput.accept(HerobrineVesselsModItems.BROKEN_DIAMOND_BOOTS.get());
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
