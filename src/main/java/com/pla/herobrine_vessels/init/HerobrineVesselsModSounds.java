package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class HerobrineVesselsModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, HerobrineVessels.MOD_ID);
    public static final DeferredHolder<SoundEvent, SoundEvent> LASER_BLAST_2 = register("laser_blast_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARDEN_CONSUMPTION = register("warden_consumption");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELITE_FORM_TRANSFORM = register("elite_form_transform");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELITE_PHASE_GATHER = register("elite_phase_gather");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELITE_PHASE_RELEASE = register("elite_phase_release");

    public static final DeferredHolder<SoundEvent, SoundEvent> ARMORED_HEROBRINE_SAY_ON_DEATH = register("armored_herobrine_say_on_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARMORED_HEROBRINE_SAY = register("armored_herobrine_say");
    public static final DeferredHolder<SoundEvent, SoundEvent> INFECTED_THE_MOSTMOISTBURRIT0_SAY_ON_SPAWN = register("infected_the_most_moisburrit0_say_on_spawn");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELITE_HEROBRINE_SAY = register("elite_herobrine_say");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELITE_HEROBRINE_WEAPON_SCREAMING = register("elite_herobrine_weapon_screaming");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELITE_HEROBRINE_SAY_SECOND_FORM_RELEASE = register("elite_herobrine_say_second_form_release");
    public static final DeferredHolder<SoundEvent, SoundEvent> KNOCKED_ELITE_HEROBRINE_SAY_ON_SPAWN = register("knocked_elite_herobrine_say_on_spawn");
    public static final DeferredHolder<SoundEvent, SoundEvent> KNOCKED_ELITE_HEROBRINE_SAY_ON_BEING_EATEN = register("knocked_elite_herobrine_say_on_being_eaten");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_CLONE_SAY_ON_SPAWN = register("herobrine_clone_say_on_spawn");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_CLONE_SAY_ON_HURT = register("herobrine_clone_say_on_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_CLONE_SAY_ON_DEATH = register("herobrine_clone_say_on_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_CLONE_SAY = register("herobrine_clone_say");
    public static final DeferredHolder<SoundEvent, SoundEvent> NULL_SAY = register("null_say");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHADOW_HEROBRINE_SAY_OBSIDIAN_MACHINE_GUN = register("shadow_herobrine_say_obsidian_machine_gun");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHADOW_HEROBRINE_SAY_ON_PHASE_2 = register("shadow_herobrine_say_on_phase_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHADOW_HEROBRINE_SAY_ON_SPAWN = register("shadow_herobrine_say_on_spawn");

    public static final DeferredHolder<SoundEvent, SoundEvent> THUNDER_BREATH = register("thunder_breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_SUMMON = register("portal_summon");
    public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_TRANSPORT = register("portal_transport");
    public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_NATURAL = register("portal_natural");
    public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_ENTER = register("portal_enter");
    public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_EXIT = register("portal_exit");
    public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_OPEN = register("portal_open");
    public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_FIZZLE = register("portal_fizzle");
    public static final DeferredHolder<SoundEvent, SoundEvent> PORTAL_AMBIENT = register("portal_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SELF_REQUESTING_ASSISTANCE = register("self_requesting_assistance");
    public static final DeferredHolder<SoundEvent, SoundEvent> GREG_REQUESTING_ASSISTANCE = register("greg_requesting_assistance");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_UNDERSTOOD = register("herobrine_understood");

    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_AMBIENT_SOUND = register("entity.dragon.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_STEP_SOUND = register("entity.dragon.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_DEATH_SOUND = register("entity.dragon.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_THUNDER_SHOOT_SOUND = register("entity.dragon.thunder_shoot");


    public static final DeferredHolder<SoundEvent, SoundEvent> REAPER_FIRE = register("reaper_fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> REAPER_SUMMON = register("reaper_summon");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLEDGE_HAMMER = register("sledge_hammer");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_ARRIVAL_VOICE = register("herobrine_arrival_voice");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_VESSEL_ARMORED_HEROBRINE_WHEN_FIGHTING = register("speech/vessel/armored_herobrine_when_fighting");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_VESSEL_ARMOR_HEROBRINE_SAY_LETS_SERVE = register("speech/vessel/armor_herobrine_say_lets_serve");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_VESSEL_OBSIDIAN_MACHINE_GUN = register("speech/vessel/obsidian_machine_gun");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_VESSEL_REQUESTING_ASSISTANCE = register("speech/vessel/requesting_assistance");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_VESSEL_SILENCE_I_SHALL_NOT_WASTE_MY_BREATH_IN_SCAM_LIKE_YOU = register("speech/vessel/silence_i_shall_not_waste_my_breath_in_scam_like_you");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_VESSEL_SELF_REQUESTING_ASSISTANCE = register("speech/vessel/self_requesting_assistance");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_VESSEL_GREG_REQUESTING_ASSISTANCE = register("speech/vessel/greg_requesting_assistance");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_VESSEL_UNDERSTOOD = register("speech/vessel/understood");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_ELITE_MANY_WORTHY_VESSELS = register("speech/elite/many_worthy_vessels");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_ELITE_YOU_CAN_NOT_STOP_ME = register("speech/elite/you_can_not_stop_me");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_ELITE_YOU_KNOW_I_AM_A_CREATOR = register("speech/elite/you_know_i_am_a_creator");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_ELITE_FOR_HOW_CAN = register("speech/elite/for_how_can");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_ELITE_SO_YOU_KNOW_I_CAN_NT_BE_DESTROY = register("speech/elite/so_you_know_i_can_nt_be_destroy");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_ELITE_SECOND_FORM_RELEASE = register("speech/elite/second_form_release");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_0 = register("speech/clone/are_you_talking_about_me");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_1 = register("speech/clone/whoever_gets_in_my_way_shall_be_eliminated");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_2 = register("speech/clone/resistance_is_futile");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_3 = register("speech/clone/herobrine_hurt_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_4 = register("speech/clone/herobrine_hurt_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_5 = register("speech/clone/enough");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_6 = register("speech/clone/herobrine_attack_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_7 = register("speech/clone/herobrine_attack_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_8 = register("speech/clone/herobrine_attack_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_9 = register("speech/clone/herobrine_breath");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_10 = register("speech/clone/how_foolish");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_11 = register("speech/clone/im_a_god");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPEECH_CLONE_12 = register("speech/clone/herobrine_lets_begin");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_ARRIVE = register("herobrine_arrive");
    public static final DeferredHolder<SoundEvent, SoundEvent> LOW_CLONE_DESTROY = register("low_clone_destroy");

    public static final DeferredHolder<SoundEvent, SoundEvent> BLACK_HOLE_AMBIENT = register("entity.black_hole.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLACK_HOLE_VANISH = register("entity.black_hole.vanish");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLACK_HOLE_CHARGE = register("entity.black_hole.charge");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, name)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
