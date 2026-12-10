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
    public static ForgeConfigSpec.DoubleValue REALM_VULNERABILITY_DAYS;
    public static ForgeConfigSpec.DoubleValue GOD_ARRIVAL_CHECK_MINUTES;
    public static ForgeConfigSpec.DoubleValue GOD_ARRIVAL_CHANCE;
    public static ForgeConfigSpec.DoubleValue REALM_GOD_HEALTH;
    public static ForgeConfigSpec.DoubleValue GOD_STALKING_MIN_MINUTES;
    public static ForgeConfigSpec.DoubleValue GOD_STALKING_MAX_MINUTES;
    public static ForgeConfigSpec.DoubleValue GOD_STALKING_CHANCE;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> LOW_HEROBRINE_CLONE_WEAPONS;

    public static ForgeConfigSpec.DoubleValue ELITE_KNOCKED_EAT_MINUTES;

    static {
        ELITE_KNOCKED_EAT_MINUTES = BUILDER.comment("In-game minutes before a newly knocked elite calls its one consuming Warden. Existing saved countdowns finish normally.")
                .defineInRange("eliteKnockedEatMinutes", 1.0D, 0.01D, 10080.0D);
        GOD_STALKING_MIN_MINUTES = BUILDER.comment("Minimum in-game minutes between harmless sky-sighting rolls. Independent of difficulty; disabled while Herobrine is defeated.")
                .defineInRange("godStalkingMinMinutes", 3D, .1D, 1440D);
        GOD_STALKING_MAX_MINUTES = BUILDER.comment("Maximum in-game minutes between harmless sky-sighting rolls.")
                .defineInRange("godStalkingMaxMinutes", 7D, .1D, 1440D);
        GOD_STALKING_CHANCE = BUILDER.comment("Chance per sky-sighting roll. Zero disables sightings. Never spawns during a God arrival or realm battle.")
                .defineInRange("godStalkingChance", .5D, 0D, 1D);
        REALM_VULNERABILITY_DAYS = BUILDER.comment("Real-life days after a successful realm escape during which Herobrine may arrive. Includes server downtime. Failed fights do not reset this deadline.")
                .defineInRange("realmVulnerabilityDays", 3.0D, 0.001D, 365.0D);
        GOD_ARRIVAL_CHECK_MINUTES = BUILDER.comment("Real-time minutes between natural arrival rolls while the vulnerability window is open.")
                .defineInRange("godArrivalCheckMinutes", 10.0D, 0.1D, 1440.0D);
        GOD_ARRIVAL_CHANCE = BUILDER.comment("Chance per arrival check. A roll may fail; an arrival is not guaranteed before the window expires.")
                .defineInRange("godArrivalChance", 0.15D, 0.0D, 1.0D);
        REALM_GOD_HEALTH = BUILDER.comment("Herobrine's total health across the seven realm boss stages.")
                .defineInRange("realmGodHealth", 1400.0D, 70.0D, 100000.0D);
        GOD_EVENT_MIN_MINUTES = BUILDER.comment("Minimum duration of the original Herobrine event, in minutes. Fractional minutes are allowed.")
                .defineInRange("godEventMinMinutes", 5D, 0.25D, 60.0D);
        GOD_EVENT_MAX_MINUTES = BUILDER.comment("Maximum duration of the original Herobrine event, in minutes. Fractional minutes are allowed.")
                .defineInRange("godEventMaxMinutes", 10.0D, 0.25D, 60.0D);
        HEROBRINE_POSSESS_RATE = BUILDER.comment(
                        "Chance for Herobrine to possess a player or a Player NPC (from Smart NPC) into a low clone")
                .defineInRange("herobrinePossessRate", 1.0, 0, 1);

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
                        "player_npc_factions:paladin_sword",
                        "annoyinglib:diamond_greataxe",
                        "annoyinglib:diamond_armblade",
                        "annoyinglib:diamond_sickle",
                        "annoyinglib:double_diamond_glaive",
                        "annoyinglib:diamond_moon_blade"
                ), entry -> entry instanceof String itemId && ResourceLocation.tryParse(itemId) != null);
        SPEC = BUILDER.build();
    }
}
