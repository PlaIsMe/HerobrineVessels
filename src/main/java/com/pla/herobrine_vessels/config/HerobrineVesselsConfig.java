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
    public static ForgeConfigSpec.DoubleValue GOD_EVENT_MIN_MINUTES;
    public static ForgeConfigSpec.DoubleValue GOD_EVENT_MAX_MINUTES;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> LOW_HEROBRINE_CLONE_WEAPONS;

    static {
        GOD_EVENT_MIN_MINUTES = BUILDER.comment("Minimum duration of the original Herobrine event, in minutes. Fractional minutes are allowed.")
                .defineInRange("godEventMinMinutes", 5D, 0.25D, 60.0D);
        GOD_EVENT_MAX_MINUTES = BUILDER.comment("Maximum duration of the original Herobrine event, in minutes. Fractional minutes are allowed.")
                .defineInRange("godEventMaxMinutes", 10.0D, 0.25D, 60.0D);
        HEROBRINE_POSSESS_RATE = BUILDER.comment(
                        "Chance for Herobrine to possess a player or a Player NPC (from Smart NPC) into a low clone")
                .defineInRange("herobrinePossessRate", 0.5, 0, 1);

        HEROBRINE_RECALL_MIN_TIME = BUILDER.comment(
                        "The minimum value (in minutes) for Herobrine's random recall time. This value should be lower than or equal the maximum. " +
                                "After a random time between min and max, Herobrine will vanish and return to the Herobrine dimension.")
                .defineInRange("herobrineRecallMinTime", 5, 1, 10080);

        HEROBRINE_RECALL_MAX_TIME = BUILDER.comment(
                        "The maximum value (in minutes) for Herobrine's random recall time. This value should be greater than or equal to the minimum. " +
                                "After a random time between min and max, Herobrine will vanish and return to the Herobrine dimension.")
                .defineInRange("herobrineRecallMaxTime", 15, 1, 10080);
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
