package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class HerobrineVesselsModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, HerobrineVessels.MOD_ID);

    public static final RegistryObject<SoundEvent> ARMORED_HEROBRINE_SAY_ON_DEATH = register("armored_herobrine_say_on_death");
    public static final RegistryObject<SoundEvent> ARMORED_HEROBRINE_SAY = register("armored_herobrine_say");
    public static final RegistryObject<SoundEvent> INFECTED_THE_MOSTMOISTBURRIT0_SAY_ON_SPAWN = register("infected_the_most_moisburrit0_say_on_spawn");
    public static final RegistryObject<SoundEvent> ELITE_HEROBRINE_SAY = register("elite_herobrine_say");
    public static final RegistryObject<SoundEvent> ELITE_HEROBRINE_WEAPON_SCREAMING = register("elite_herobrine_weapon_screaming");
    public static final RegistryObject<SoundEvent> ELITE_HEROBRINE_SAY_SECOND_FORM_RELEASE = register("elite_herobrine_say_second_form_release");
    public static final RegistryObject<SoundEvent> KNOCKED_ELITE_HEROBRINE_SAY_ON_SPAWN = register("knocked_elite_herobrine_say_on_spawn");
    public static final RegistryObject<SoundEvent> KNOCKED_ELITE_HEROBRINE_SAY_ON_BEING_EATEN = register("knocked_elite_herobrine_say_on_being_eaten");
    public static final RegistryObject<SoundEvent> HEROBRINE_CLONE_SAY_ON_SPAWN = register("herobrine_clone_say_on_spawn");
    public static final RegistryObject<SoundEvent> HEROBRINE_CLONE_SAY_ON_HURT = register("herobrine_clone_say_on_hurt");
    public static final RegistryObject<SoundEvent> HEROBRINE_CLONE_SAY_ON_DEATH = register("herobrine_clone_say_on_death");
    public static final RegistryObject<SoundEvent> HEROBRINE_CLONE_SAY = register("herobrine_clone_say");
    public static final RegistryObject<SoundEvent> NULL_SAY = register("null_say");
    public static final RegistryObject<SoundEvent> SHADOW_HEROBRINE_SAY_OBSIDIAN_MACHINE_GUN = register("shadow_herobrine_say_obsidian_machine_gun");
    public static final RegistryObject<SoundEvent> SHADOW_HEROBRINE_SAY_ON_PHASE_2 = register("shadow_herobrine_say_on_phase_2");
    public static final RegistryObject<SoundEvent> SHADOW_HEROBRINE_SAY_ON_SPAWN = register("shadow_herobrine_say_on_spawn");

    public static final RegistryObject<SoundEvent> THUNDER_BREATH = register("thunder_breath");
    public static final RegistryObject<SoundEvent> PORTAL_SUMMON = register("portal_summon");
    public static final RegistryObject<SoundEvent> PORTAL_TRANSPORT = register("portal_transport");
    public static final RegistryObject<SoundEvent> PORTAL_NATURAL = register("portal_natural");
    public static final RegistryObject<SoundEvent> PORTAL_ENTER = register("portal_enter");
    public static final RegistryObject<SoundEvent> PORTAL_EXIT = register("portal_exit");
    public static final RegistryObject<SoundEvent> PORTAL_OPEN = register("portal_open");
    public static final RegistryObject<SoundEvent> PORTAL_FIZZLE = register("portal_fizzle");
    public static final RegistryObject<SoundEvent> PORTAL_AMBIENT = register("portal_ambient");
    public static final RegistryObject<SoundEvent> SELF_REQUESTING_ASSISTANCE = register("self_requesting_assistance");
    public static final RegistryObject<SoundEvent> GREG_REQUESTING_ASSISTANCE = register("greg_requesting_assistance");
    public static final RegistryObject<SoundEvent> HEROBRINE_UNDERSTOOD = register("herobrine_understood");

    public static final RegistryObject<SoundEvent> DRAGON_AMBIENT_SOUND = register("entity.dragon.ambient");
    public static final RegistryObject<SoundEvent> DRAGON_STEP_SOUND = register("entity.dragon.step");
    public static final RegistryObject<SoundEvent> DRAGON_DEATH_SOUND = register("entity.dragon.death");
    public static final RegistryObject<SoundEvent> DRAGON_THUNDER_SHOOT_SOUND = register("entity.dragon.thunder_shoot");


    public static final RegistryObject<SoundEvent> REAPER_FIRE = register("reaper_fire");
    public static final RegistryObject<SoundEvent> REAPER_SUMMON = register("reaper_summon");
    public static final RegistryObject<SoundEvent> SLEDGE_HAMMER = register("sledge_hammer");
    public static final RegistryObject<SoundEvent> HEROBRINE_ARRIVE = register("herobrine_arrive");
    public static final RegistryObject<SoundEvent> LOW_CLONE_DESTROY = register("low_clone_destroy");

    public static final RegistryObject<SoundEvent> BLACK_HOLE_AMBIENT = register("entity.black_hole.ambient");
    public static final RegistryObject<SoundEvent> BLACK_HOLE_VANISH = register("entity.black_hole.vanish");
    public static final RegistryObject<SoundEvent> BLACK_HOLE_CHARGE = register("entity.black_hole.charge");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, name)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
