package com.pla.herobrine_vessels.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class HerobrineVesselsConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;
    public static ForgeConfigSpec.ConfigValue<Double> HEROBRINE_POSSESS_RATE;
    public static ForgeConfigSpec.ConfigValue<Integer> HEROBRINE_RECALL_MIN_TIME;
    public static ForgeConfigSpec.ConfigValue<Integer> HEROBRINE_RECALL_MAX_TIME;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> LOW_HEROBRINE_CLONE_WEAPONS;

    static {
        HEROBRINE_POSSESS_RATE = BUILDER.comment(
                        "[ONLY WORK WHEN SmartNpc is installed] Chance for Herobrine possess another player npc into Low Herobrine Clone")
                .defineInRange("herobrinePossessRate", 0.5, 0, 1);

        HEROBRINE_RECALL_MIN_TIME = BUILDER.comment(
                        "The minimum value (in minutes) for Herobrine's random recall time. This value should be lower than or equal the maximum. " +
                                "After a random time between min and max, Herobrine will vanish and return to the Herobrine dimension.")
                .defineInRange("herobrineRecallMinTime", 60, 1, 10080);

        HEROBRINE_RECALL_MAX_TIME = BUILDER.comment(
                        "The maximum value (in minutes) for Herobrine's random recall time. This value should be greater than or equal to the minimum. " +
                                "After a random time between min and max, Herobrine will vanish and return to the Herobrine dimension.")
                .defineInRange("herobrineRecallMaxTime", 300, 1, 10080);
        LOW_HEROBRINE_CLONE_WEAPONS = BUILDER.comment(
                        "Item IDs used when Greg, an injured elite, or a support caster equips a low Herobrine clone.",
                        "Applies to both low Herobrine and low shadow Herobrine clones. Missing items and minecraft:air are skipped.",
                        "If no configured items are available, minecraft:diamond_sword and minecraft:diamond_axe are used.")
                .defineListAllowEmpty("lowHerobrineCloneWeapons", List.of(
                        "minecraft:diamond_sword",
                        "minecraft:diamond_axe",
                        "annoyinglib:diamond_attractor_sword",
                        "annoyinglib:diamond_blaster_sword",
                        "annoyinglib:hooked_diamond_sword",
                        "annoyinglib:diamond_warblade",
                        "annoyinglib:diamond_falchion",
                        "annoyinglib:diamond_great_falchion",
                        "annoyinglib:diamond_sabre",
                        "annoyinglib:diamond_longsword",
                        "annoyinglib:diamond_chipped_longsword",
                        "legendary_npcs:paladin_sword",
                        "annoyinglib:diamond_greataxe",
                        "annoyinglib:diamond_armblade",
                        "annoyinglib:diamond_sickle",
                        "annoyinglib:double_diamond_glaive",
                        "annoyinglib:diamond_moon_blade"
                ), entry -> entry instanceof String itemId && ResourceLocation.tryParse(itemId) != null);
        SPEC = BUILDER.build();
    }
}
