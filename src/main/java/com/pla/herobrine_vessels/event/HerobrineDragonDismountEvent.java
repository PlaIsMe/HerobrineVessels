package com.pla.herobrine_vessels.event;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.herobrine_vessels.entity.HerobrineDragonEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HerobrineDragonDismountEvent {

    @SubscribeEvent
    public static void onMount(EntityMountEvent event) {
        if (!event.isDismounting()) return;
        if (!(event.getEntityBeingMounted() instanceof HerobrineDragonEntity dragon)) return;
        if (dragon.level().isClientSide) return;

        if (!dragon.onGround() && !dragon.isNearGround() && event.getEntityMounting() instanceof LivingEntity livingEntity) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 2));
        }
    }
}