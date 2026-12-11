package com.pla.herobrine_vessels.mixin;

import com.pla.herobrine_vessels.world.VoidMobCut;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hold travel while leaving the server player's connection and inventory ticks active. */
@Mixin(LivingEntity.class)
public abstract class VoidCutServerPlayerTickMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void vessels$holdCutPlayer(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player && VoidMobCut.hold(player)) ci.cancel();
    }
}
