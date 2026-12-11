package com.pla.herobrine_vessels.util;

import com.pla.annoyinglib.speech.MobSpeech;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.annoyinglib.config.AnnoyingLibConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Map;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;

public final class HerobrineSpeech {
    public static final int ARRIVAL_TICKS = RigAnimationSpecs.HEROBRINE_GOD_SPEECH_TICKS;
    public static final int ASCENT_TICKS = 80;
    public static final int INTRO_TICKS = ASCENT_TICKS + ARRIVAL_TICKS + RigAnimationSpecs.HEROBRINE_GOD_SPEECH_RECOVERY_TICKS;
    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("herobrine_vessels", path); }
    public static void arrival(LivingEntity entity) {
        if (AnnoyingLibConfig.TURN_ON_NPC_VOICE.get()) MobSpeech.play(entity, id("herobrine_arrival"), id("herobrine_arrival_voice"), ARRIVAL_TICKS, 1, 1);
    }
    /** Explicit opt-in for visible mouths; covered elite cheeks use a separate profile. */
    public static boolean supportsMouth(LivingEntity entity) {
        var type = entity.getType();
        return type == HerobrineVesselsModEntities.HEROBRINE_CLONE.get()
                || type == HerobrineVesselsModEntities.SHADOW_HEROBRINE_CLONE.get()
                || type == HerobrineVesselsModEntities.HEROBRINE_GREG.get()
                || type == HerobrineVesselsModEntities.HEROBRINE_7.get()
                || type == HerobrineVesselsModEntities.ARMORED_HEROBRINE.get()
                || type == HerobrineVesselsModEntities.SHADOW_HEROBRINE.get();
    }

    public static boolean supportsCoveredSpeech(LivingEntity entity) {
        var type = entity.getType();
        return type == HerobrineVesselsModEntities.AEGIS_HEROBRINE.get()
                || type == HerobrineVesselsModEntities.SLEDGEHAMMER_HEROBRINE.get()
                || type == HerobrineVesselsModEntities.SWORDSMAN_HEROBRINE.get()
                || type == HerobrineVesselsModEntities.REAPER_HEROBRINE.get()
                || type == HerobrineVesselsModEntities.GLAIVE_HEROBRINE.get();
    }

    /** Retained for existing callers; all opted-in vessels use the same exact-clip route. */
    public static boolean cloneVoice(LivingEntity entity, SoundEvent sound, float volume, float pitch) {
        return vesselVoice(entity, sound, volume, pitch);
    }

    public static boolean vesselVoice(LivingEntity entity, SoundEvent sound, float volume, float pitch) {
        if (!supportsMouth(entity) && !supportsCoveredSpeech(entity)) return false;
        if (entity.level().isClientSide || !entity.isAlive()) return false;
        ResourceLocation soundId = BuiltInRegistries.SOUND_EVENT.getKey(sound);
        if (soundId == null || !soundId.getNamespace().equals("herobrine_vessels")) return false;
        String[] choices = switch (soundId.getPath()) {
            case "herobrine_clone_say_on_spawn" -> new String[]{"speech/clone/are_you_talking_about_me", "speech/clone/whoever_gets_in_my_way_shall_be_eliminated", "speech/clone/resistance_is_futile"};
            case "herobrine_clone_say_on_hurt" -> new String[]{"speech/clone/herobrine_hurt_1", "speech/clone/herobrine_hurt_2"};
            case "herobrine_clone_say" -> new String[]{"speech/clone/enough", "speech/clone/herobrine_attack_1", "speech/clone/herobrine_attack_2", "speech/clone/herobrine_attack_3", "speech/clone/herobrine_breath", "speech/clone/how_foolish", "speech/clone/im_a_god", "speech/clone/herobrine_lets_begin"};
            case "armored_herobrine_say" -> new String[]{"speech/vessel/armored_herobrine_when_fighting", "speech/vessel/armor_herobrine_say_lets_serve"};
            case "shadow_herobrine_say_obsidian_machine_gun" -> new String[]{"speech/vessel/obsidian_machine_gun"};
            case "shadow_herobrine_say_on_phase_2" -> new String[]{"speech/vessel/requesting_assistance"};
            case "shadow_herobrine_say_on_spawn" -> new String[]{"speech/vessel/silence_i_shall_not_waste_my_breath_in_scam_like_you"};
            case "self_requesting_assistance" -> new String[]{"speech/vessel/self_requesting_assistance"};
            case "greg_requesting_assistance" -> new String[]{"speech/vessel/greg_requesting_assistance"};
            case "herobrine_understood" -> new String[]{"speech/vessel/understood"};
            case "elite_herobrine_say" -> new String[]{"speech/elite/many_worthy_vessels", "speech/elite/you_can_not_stop_me", "speech/elite/you_know_i_am_a_creator", "speech/elite/for_how_can", "speech/elite/so_you_know_i_can_nt_be_destroy"};
            case "elite_herobrine_say_second_form_release" -> new String[]{"speech/elite/second_form_release"};
            default -> null;
        };
        if (choices == null) return false;
        if (entity.isSilent() || !AnnoyingLibConfig.TURN_ON_NPC_VOICE.get()) return true;
        String line = choices[entity.getRandom().nextInt(choices.length)];
        MobSpeech.play(entity, id(line), id(line), (int)Math.ceil(DURATIONS.get(line) / Math.max(.01F, pitch)), volume, pitch);
        return true;
    }
    private static final Map<String,Integer> DURATIONS = Map.ofEntries(
            Map.entry("speech/clone/are_you_talking_about_me", 83),
            Map.entry("speech/clone/whoever_gets_in_my_way_shall_be_eliminated", 142),
            Map.entry("speech/clone/resistance_is_futile", 66),
            Map.entry("speech/clone/herobrine_hurt_1", 79),
            Map.entry("speech/clone/herobrine_hurt_2", 96),
            Map.entry("speech/clone/enough", 39),
            Map.entry("speech/clone/herobrine_attack_1", 16),
            Map.entry("speech/clone/herobrine_attack_2", 22),
            Map.entry("speech/clone/herobrine_attack_3", 27),
            Map.entry("speech/clone/herobrine_breath", 125),
            Map.entry("speech/clone/how_foolish", 48),
            Map.entry("speech/clone/im_a_god", 37),
            Map.entry("speech/clone/herobrine_lets_begin", 57),
            Map.entry("speech/vessel/armored_herobrine_when_fighting", 363),
            Map.entry("speech/vessel/armor_herobrine_say_lets_serve", 281),
            Map.entry("speech/vessel/obsidian_machine_gun", 68),
            Map.entry("speech/vessel/requesting_assistance", 159),
            Map.entry("speech/vessel/silence_i_shall_not_waste_my_breath_in_scam_like_you", 120),
            Map.entry("speech/vessel/self_requesting_assistance", 41),
            Map.entry("speech/vessel/greg_requesting_assistance", 54),
            Map.entry("speech/vessel/understood", 142),
            Map.entry("speech/elite/many_worthy_vessels", 281),
            Map.entry("speech/elite/you_can_not_stop_me", 162),
            Map.entry("speech/elite/you_know_i_am_a_creator", 185),
            Map.entry("speech/elite/for_how_can", 170),
            Map.entry("speech/elite/so_you_know_i_can_nt_be_destroy", 98),
            Map.entry("speech/elite/second_form_release", 119)
    );
    private HerobrineSpeech() {}
}
