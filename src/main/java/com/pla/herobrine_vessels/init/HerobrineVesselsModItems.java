package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.herobrine_vessels.item.HerobrineCapeItem;
import com.pla.herobrine_vessels.item.HerobrineSpawnEggItem;
import com.pla.herobrine_vessels.item.BedrockWeaponItem;
import com.pla.herobrine_vessels.item.BrokenDiamondArmorItem;
import com.pla.herobrine_vessels.item.DemoniacVoltageReaverBladeItem;
import com.pla.herobrine_vessels.item.DemoniacVoltageReaverFragmentItem;
import com.pla.herobrine_vessels.item.DemoniacVoltageReaverHiltItem;
import com.pla.herobrine_vessels.item.DemoniacVoltageReaverItem;
import com.pla.herobrine_vessels.item.EliteObsidianBigItem;
import com.pla.herobrine_vessels.item.EliteObsidianBodyItem;
import com.pla.herobrine_vessels.item.EliteObsidianItem;
import com.pla.herobrine_vessels.item.EliteObsidianLongItem;
import com.pla.herobrine_vessels.item.EnchantedEnderPearlItem;
import com.pla.herobrine_vessels.item.EnderAegisItem;
import com.pla.herobrine_vessels.item.EnderAegisProjectileItem;
import com.pla.herobrine_vessels.item.EnderGlaiveItem;
import com.pla.herobrine_vessels.item.EnderSlayerScytheItem;
import com.pla.herobrine_vessels.item.HerobrineEnderEyeItem;
import com.pla.herobrine_vessels.item.HerobrineObsidianDiamondArmorChestplateItem;
import com.pla.herobrine_vessels.item.HerobrineObsidianDiamondArmorHelmetItem;
import com.pla.herobrine_vessels.item.NullAxeItem;
import com.pla.herobrine_vessels.item.NullHoeItem;
import com.pla.herobrine_vessels.item.NullPickaxeItem;
import com.pla.herobrine_vessels.item.NullShovelItem;
import com.pla.herobrine_vessels.item.NullSwordItem;
import com.pla.herobrine_vessels.item.NullWeaponItem;
import com.pla.herobrine_vessels.item.ObsidianSledgehammerItem;
import com.pla.herobrine_vessels.item.ObsidianWeaponItem;
import com.pla.herobrine_vessels.item.RitualFlintAndSteelItem;
import com.pla.herobrine_vessels.item.ShadowObsidianBurstItem;
import com.pla.herobrine_vessels.item.ShadowObsidianPillarItem;
import com.pla.herobrine_vessels.item.ShadowObsidianStraightItem;
import com.pla.herobrine_vessels.item.ShadowObsidianSwordItem;
import com.pla.herobrine_vessels.item.ShadowObsidianWeaponItem;
import com.pla.herobrine_vessels.item.TransporterFragmentItem;
import com.pla.herobrine_vessels.item.WardenAxeItem;

import com.pla.annoyinglib.item.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

public class HerobrineVesselsModItems {
    public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(BuiltInRegistries.ITEM, HerobrineVessels.MOD_ID);
    public static final DeferredHolder<Item, Item> HEROBRINE_CAPE = REGISTRY.register("herobrine_cape", HerobrineCapeItem::new);
    public static final DeferredHolder<Item, Item> RITUAL_FLINT_AND_STEEL = REGISTRY.register("ritual_flint_and_steel", RitualFlintAndSteelItem::new);
    public static final DeferredHolder<Item, Item> HEROBRINE_7_SPAWN_EGG = registerSpawnEgg("herobrine_7_spawn_egg", HerobrineVesselsModEntities.HEROBRINE_7);

    private static DeferredHolder<Item, Item> registerSpawnEgg(String name, Supplier<? extends EntityType<? extends Mob>> entityType) {
        return REGISTRY.register(name, () -> new DeferredSpawnEggItem(entityType, 0xFFFFFF, 0xFFFFFF, new Properties()));
    }

    // Spawn egg
    public static final DeferredHolder<Item, Item> HEROBRINE_SPAWN_EGG = REGISTRY.register("herobrine_spawn_egg", HerobrineSpawnEggItem::new);

    public static final DeferredHolder<Item, Item> HEROBRINE_CLONE_SPAWN_EGG = registerSpawnEgg("herobrine_clone_spawn_egg", HerobrineVesselsModEntities.HEROBRINE_CLONE);
    public static final DeferredHolder<Item, Item> SHADOW_HEROBRINE_CLONE_SPAWN_EGG = registerSpawnEgg("shadow_herobrine_clone_spawn_egg", HerobrineVesselsModEntities.SHADOW_HEROBRINE_CLONE);
    public static final DeferredHolder<Item, Item> TRANSPORTER_HEROBRINE_CLONE_SPAWN_EGG = registerSpawnEgg("transporter_herobrine_clone_spawn_egg", HerobrineVesselsModEntities.TRANSPORTER_HEROBRINE_CLONE);
    public static final DeferredHolder<Item, Item> HEROBRINE_GREG_SPAWN_EGG = registerSpawnEgg("herobrine_greg_spawn_egg", HerobrineVesselsModEntities.HEROBRINE_GREG);
    public static final DeferredHolder<Item, Item> LOW_HEROBRINE_CLONE_SPAWN_EGG = registerSpawnEgg("low_herobrine_clone_spawn_egg", HerobrineVesselsModEntities.LOW_HEROBRINE_CLONE);
    public static final DeferredHolder<Item, Item> LOW_SHADOW_HEROBRINE_CLONE_SPAWN_EGG = registerSpawnEgg("low_shadow_herobrine_clone_spawn_egg", HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE);

    public static final DeferredHolder<Item, Item> NULL_SPAWN_EGG = registerSpawnEgg("null_spawn_egg", HerobrineVesselsModEntities.NULL);
    public static final DeferredHolder<Item, Item> ARMORED_HEROBRINE_SPAWN_EGG = registerSpawnEgg("armored_herobrine_spawn_egg", HerobrineVesselsModEntities.ARMORED_HEROBRINE);
    public static final DeferredHolder<Item, Item> DARK_HEROBRINE_SPAWN_EGG = registerSpawnEgg("shadow_herobrine_spawn_egg", HerobrineVesselsModEntities.SHADOW_HEROBRINE);
    public static final DeferredHolder<Item, Item> GLAIVE_HEROBRINE_SPAWN_EGG = registerSpawnEgg("glaive_herobrine_spawn_egg", HerobrineVesselsModEntities.GLAIVE_HEROBRINE);
    public static final DeferredHolder<Item, Item> REAPER_HEROBRINE_SPAWN_EGG = registerSpawnEgg("reaper_herobrine_spawn_egg", HerobrineVesselsModEntities.REAPER_HEROBRINE);
    public static final DeferredHolder<Item, Item> SWORDSMAN_HEROBRINE_SPAWN_EGG = registerSpawnEgg("swordsman_herobrine_spawn_egg", HerobrineVesselsModEntities.SWORDSMAN_HEROBRINE);
    public static final DeferredHolder<Item, Item> AEGIS_HEROBRINE_SPAWN_EGG = registerSpawnEgg("aegis_herobrine_spawn_egg", HerobrineVesselsModEntities.AEGIS_HEROBRINE);
    public static final DeferredHolder<Item, Item> SLEDGEHAMMER_HEROBRINE_SPAWN_EGG = registerSpawnEgg("sledgehammer_herobrine_spawn_egg", HerobrineVesselsModEntities.SLEDGEHAMMER_HEROBRINE);

    // ------------------------------

    // Misc item

    public static final DeferredHolder<Item, Item> TRANSPORTER_FRAGMENT = HerobrineVesselsModItems.REGISTRY.register("transporter_fragment", TransporterFragmentItem::new);

    public static final DeferredHolder<Item, Item> ENCHANTED_ENDER_PEARL = HerobrineVesselsModItems.REGISTRY.register("enchanted_ender_pearl", EnchantedEnderPearlItem::new);

    public static final DeferredHolder<Item, Item> ENDER_AEGIS_PROJECTILE = HerobrineVesselsModItems.REGISTRY.register("ender_aegis_projectile", EnderAegisProjectileItem::new);
    public static final DeferredHolder<Item, Item> SHADOW_OBSIDIAN_BURST = HerobrineVesselsModItems.REGISTRY.register("shadow_obsidian_burst", ShadowObsidianBurstItem::new);
    public static final DeferredHolder<Item, Item> SHADOW_OBSIDIAN_STRAIGHT = HerobrineVesselsModItems.REGISTRY.register("shadow_obsidian_straight", ShadowObsidianStraightItem::new);
    public static final DeferredHolder<Item, Item> DEMONIAC_VOLTAGE_REAVER_BLADE = HerobrineVesselsModItems.REGISTRY.register("demoniac_voltage_reaver_blade", DemoniacVoltageReaverBladeItem::new);
    public static final DeferredHolder<Item, Item> DEMONIAC_VOLTAGE_REAVER_FRAGMENT = HerobrineVesselsModItems.REGISTRY.register("demoniac_voltage_reaver_fragment", DemoniacVoltageReaverFragmentItem::new);
    public static final DeferredHolder<Item, Item> DEMONIAC_VOLTAGE_REAVER_HILT = HerobrineVesselsModItems.REGISTRY.register("demoniac_voltage_reaver_hilt", DemoniacVoltageReaverHiltItem::new);
    public static final DeferredHolder<Item, Item> ELITE_OBSIDIAN = HerobrineVesselsModItems.REGISTRY.register("elite_obsidian", EliteObsidianItem::new);
    public static final DeferredHolder<Item, Item> ELITE_OBSIDIAN_LONG = HerobrineVesselsModItems.REGISTRY.register("elite_obsidian_long", EliteObsidianLongItem::new);
    public static final DeferredHolder<Item, Item> ELITE_OBSIDIAN_BIG = HerobrineVesselsModItems.REGISTRY.register("elite_obsidian_big", EliteObsidianBigItem::new);
    public static final DeferredHolder<Item, Item> ELITE_OBSIDIAN_BODY = HerobrineVesselsModItems.REGISTRY.register("elite_obsidian_body", EliteObsidianBodyItem::new);

    // ------------------------------

    // Gems

    // ------------------------------

    // Weapon

    public static final DeferredHolder<Item, Item> SHADOW_OBSIDIAN_WEAPON = HerobrineVesselsModItems.REGISTRY.register("shadow_obsidian_weapon", ShadowObsidianWeaponItem::new);
    public static final DeferredHolder<Item, Item> OBSIDIAN_WEAPON = HerobrineVesselsModItems.REGISTRY.register("obsidian_weapon", ObsidianWeaponItem::new);
    public static final DeferredHolder<Item, Item> BEDROCK_WEAPON = HerobrineVesselsModItems.REGISTRY.register("bedrock_weapon", BedrockWeaponItem::new);

    public static final DeferredHolder<Item, Item> NULL_WEAPON = HerobrineVesselsModItems.REGISTRY.register("null_weapon", NullWeaponItem::new);
    public static final DeferredHolder<Item, Item> NULL_SWORD = HerobrineVesselsModItems.REGISTRY.register("null_sword", NullSwordItem::new);
    public static final DeferredHolder<Item, Item> NULL_AXE = HerobrineVesselsModItems.REGISTRY.register("null_axe", NullAxeItem::new);
    public static final DeferredHolder<Item, Item> NULL_PICKAXE = HerobrineVesselsModItems.REGISTRY.register("null_pickaxe", NullPickaxeItem::new);
    public static final DeferredHolder<Item, Item> NULL_SHOVEL = HerobrineVesselsModItems.REGISTRY.register("null_shovel", NullShovelItem::new);
    public static final DeferredHolder<Item, Item> NULL_HOE = HerobrineVesselsModItems.REGISTRY.register("null_hoe", NullHoeItem::new);
    public static final DeferredHolder<Item, Item> SHADOW_OBSIDIAN_PILLAR = HerobrineVesselsModItems.REGISTRY.register("shadow_obsidian_pillar", ShadowObsidianPillarItem::new);
    public static final DeferredHolder<Item, Item> ENDER_GLAIVE = HerobrineVesselsModItems.REGISTRY.register("ender_glaive", EnderGlaiveItem::new);
    public static final DeferredHolder<Item, Item> ENDER_SLAYER_SCYTHE = HerobrineVesselsModItems.REGISTRY.register("ender_slayer_scythe", EnderSlayerScytheItem::new);
    public static final DeferredHolder<Item, Item> DEMONIAC_VOLTAGE_REAVER = HerobrineVesselsModItems.REGISTRY.register("demoniac_voltage_reaver", DemoniacVoltageReaverItem::new);
    public static final DeferredHolder<Item, Item> OBSIDIAN_SLEDGEHAMMER = HerobrineVesselsModItems.REGISTRY.register("obsidian_sledgehammer", ObsidianSledgehammerItem::new);
    public static final DeferredHolder<Item, Item> ENDER_AEGIS = HerobrineVesselsModItems.REGISTRY.register("ender_aegis", EnderAegisItem::new);
    public static final DeferredHolder<Item, Item> HEROBRINE_ENDER_EYE = HerobrineVesselsModItems.REGISTRY.register("herobrine_ender_eye", HerobrineEnderEyeItem::new);
    public static final DeferredHolder<Item, Item> SHADOW_OBSIDIAN_SWORD = HerobrineVesselsModItems.REGISTRY.register("shadow_obsidian_sword", ShadowObsidianSwordItem::new);

    public static final DeferredHolder<Item, Item> WARDEN_AXE = HerobrineVesselsModItems.REGISTRY.register("warden_axe", WardenAxeItem::new);


    // ------------------------------

    // Item not shown in creative tab

    public static final DeferredHolder<Item, Item> SHADOW_OBSIDIAN_SHORT_PILLAR = block(HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_SHORT_PILLAR, null);
    public static final DeferredHolder<Item, Item> SHADOW_OBSIDIAN_MIDDLE_PILLAR = block(HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_MIDDLE_PILLAR, null);
    public static final DeferredHolder<Item, Item> SHADOW_OBSIDIAN_LONG_PILLAR = block(HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_LONG_PILLAR, null);

    public static final DeferredHolder<Item, Item> SHADOW_OBSIDIAN_ITEM = block(HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_BLOCK, null);
    public static final DeferredHolder<Item, Item> OBSIDIAN_ITEM = block(HerobrineVesselsModBlocks.OBSIDIAN_BLOCK, null);
    // ------------------------------

    // Armor

    public static final DeferredHolder<Item, Item> HEROBRINE_OBSIDIAN_DIAMOND_HELMET = HerobrineVesselsModItems.REGISTRY.register("herobrine_obsidian_diamond_helmet", HerobrineObsidianDiamondArmorHelmetItem.Helmet::new);
    public static final DeferredHolder<Item, Item> HEROBRINE_OBSIDIAN_DIAMOND_CHESTPLATE = HerobrineVesselsModItems.REGISTRY.register("herobrine_obsidian_diamond_chestplate", HerobrineObsidianDiamondArmorChestplateItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> BROKEN_DIAMOND_HELMET = HerobrineVesselsModItems.REGISTRY.register("broken_diamond_helmet", BrokenDiamondArmorItem.Helmet::new);
    public static final DeferredHolder<Item, Item> BROKEN_DIAMOND_CHESTPLATE = HerobrineVesselsModItems.REGISTRY.register("broken_diamond_chestplate", BrokenDiamondArmorItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> BROKEN_DIAMOND_LEGGINGS = HerobrineVesselsModItems.REGISTRY.register("broken_diamond_leggings", BrokenDiamondArmorItem.Leggings::new);
    public static final DeferredHolder<Item, Item> BROKEN_DIAMOND_BOOTS = HerobrineVesselsModItems.REGISTRY.register("broken_diamond_boots", BrokenDiamondArmorItem.Boots::new);

    private static DeferredHolder<Item, Item> block(DeferredHolder<Block, Block> registryobject, CreativeModeTab creativemodetab) {
        return HerobrineVesselsModItems.REGISTRY.register(registryobject.getId().getPath(), () -> new BlockItem(registryobject.get(), (new Properties())));
    }
}
