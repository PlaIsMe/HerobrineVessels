package com.pla.herobrine_vessels.mixin.client;

import com.pla.herobrine_vessels.client.renderer.VoidMobCutRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class VoidCutClientPlayerTickMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void vessels$holdCutPlayer(CallbackInfo ci) {
        if (VoidMobCutRenderer.holdLocalPlayer((LivingEntity) (Object) this)) ci.cancel();
    }
}
