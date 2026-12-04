package com.pla.herobrine_vessels.client.renderer;

import com.pla.annoyinglib.client.cape.PlayerPhysicsCapeLayer;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.item.HerobrineCapeItem;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Registers only the relic predicate/material; AnnoyingLib owns the complete player adapter. */
@Mod.EventBusSubscriber(modid=HerobrineVessels.MOD_ID, bus=Mod.EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class PlayerHerobrineCapeLayer {
    private PlayerHerobrineCapeLayer() {}

    @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers event) {
        for(String skin:event.getSkins()) {
            PlayerRenderer renderer=event.getSkin(skin);
            if(renderer!=null) PlayerPhysicsCapeLayer.install(renderer,HerobrineCapeCloth.TYPE,HerobrineCapeCloth.TEXTURE,
                    player -> player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof HerobrineCapeItem,
                    HerobrineCapeCloth.ATTACHMENT);
        }
    }
}
