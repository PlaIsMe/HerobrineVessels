package com.pla.herobrine_vessels.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Per-viewer camera and HUD preferences. */
public final class HerobrineVesselsClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue HEROBRINE_GOD_ARRIVE;
    public static final ForgeConfigSpec.BooleanValue HEROBRINE_GOD_LEAVE;
    public static final ForgeConfigSpec.BooleanValue HEROBRINE_GOD_DEATH;
    public static final ForgeConfigSpec.BooleanValue PLAYER_BEING_POSSESSED;
    public static final ForgeConfigSpec.BooleanValue HEROBRINE_RITUAL;
    public static final ForgeConfigSpec.BooleanValue HEROBRINE_INVASION;
    public static final ForgeConfigSpec.BooleanValue HEROBRINE_INVASION_LEAVE;
    public static final ForgeConfigSpec.BooleanValue VESSEL_RETURN;
    public static final ForgeConfigSpec.BooleanValue VESSELS_REALM_ARRIVE;
    public static final ForgeConfigSpec.BooleanValue TRANSPORTER_TELEPORT;
    public static final ForgeConfigSpec.BooleanValue ELITE_HEROBRINE_SECOND_FORM;

    public static final ForgeConfigSpec.BooleanValue HEROBRINE_WARDEN_EAT;
    public static final ForgeConfigSpec.BooleanValue HIDE_ELITE_BOSS_BARS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Automatic cinematic camera entry, per player. True = enter automatically; false = keep normal control.",
                "External scenes remain available through the refocus hint/key (default V) while the scene is running.",
                "Events, voices, captions and animations continue. Possession, vessel return, realm arrival and self-teleport do not support refocus.",
                "Changes apply to subsequent scenes.").push("cinematic");
        HEROBRINE_GOD_ARRIVE = builder.define("herobrine_god_arrive", true);
        HEROBRINE_GOD_LEAVE = builder.define("herobrine_god_leave", true);
        HEROBRINE_GOD_DEATH = builder.define("herobrine_god_death", true);
        PLAYER_BEING_POSSESSED = builder.define("player_being_possessed", true);
        HEROBRINE_RITUAL = builder.define("herobrine_ritual", true);
        HEROBRINE_INVASION = builder.define("herobrine_invasion", true);
        HEROBRINE_INVASION_LEAVE = builder.define("herobrine_invasion_leave", true);
        VESSEL_RETURN = builder.define("vessel_return", true);
        VESSELS_REALM_ARRIVE = builder.define("vessels_realm_arrive", true);
        TRANSPORTER_TELEPORT = builder.define("transporter_teleport", true);
        ELITE_HEROBRINE_SECOND_FORM = builder.define("elite_herobrine_second_form", true);
        HEROBRINE_WARDEN_EAT = builder.define("herobrine_warden_eat", false);
        builder.pop();
        builder.push("hud");
        HIDE_ELITE_BOSS_BARS = builder.comment("Hide the seven elite Herobrine health bars. The invasion bar stays visible.")
                .define("hide_elite_boss_bars", true);
        builder.pop();
        SPEC = builder.build();
    }

    private HerobrineVesselsClientConfig() {}
}
