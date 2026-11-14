package com.pla.herobrine_vessels.event;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class HerobrineGodAttackEvent {
    @SubscribeEvent public static void attacked(AttackEntityEvent event) {
        if (!event.getEntity().level().isClientSide && event.getTarget() instanceof HerobrineEntity god) god.reactToAttack();
    }
}
