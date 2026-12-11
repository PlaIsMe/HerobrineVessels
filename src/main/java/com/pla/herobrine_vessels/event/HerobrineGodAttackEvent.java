package com.pla.herobrine_vessels.event;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class HerobrineGodAttackEvent {
    @SubscribeEvent public static void attacked(AttackEntityEvent event) {
        if (!event.getEntity().level().isClientSide && event.getTarget() instanceof HerobrineEntity god) god.reactToAttack();
    }
}
