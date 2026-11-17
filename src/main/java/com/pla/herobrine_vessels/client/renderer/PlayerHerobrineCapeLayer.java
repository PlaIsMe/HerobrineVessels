package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.item.HerobrineCapeItem;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=HerobrineVessels.MOD_ID, bus=Mod.EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class PlayerHerobrineCapeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public PlayerHerobrineCapeLayer(PlayerRenderer parent) { super(parent); }
    @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers event) {
        for(String skin:event.getSkins()) {
            PlayerRenderer renderer=event.getSkin(skin);
            if(renderer!=null) renderer.addLayer(new PlayerHerobrineCapeLayer(renderer));
        }
    }
    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
            float swing, float amount, float partial, float age, float yaw, float pitch) {
        if(player.isInvisible() || !(player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof HerobrineCapeItem)) return;
        pose.pushPose(); getParentModel().body.translateAndRotate(pose);
        HerobrineCapeCloth.render(pose,buffers,light,player,age); pose.popPose();
    }
}
