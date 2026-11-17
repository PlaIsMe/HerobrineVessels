package com.pla.herobrine_vessels.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.herobrine_vessels.item.HerobrineCapeItem;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The worn relic takes the place of an account's cosmetic cape. */
@Mixin(CapeLayer.class)
public abstract class HerobrineCapeLayerMixin {
    @Inject(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V", at=@At("HEAD"), cancellable=true)
    private void vessels$replaceCape(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
            float swing, float amount, float partial, float age, float yaw, float pitch, CallbackInfo ci) {
        if(player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof HerobrineCapeItem) ci.cancel();
    }
}
