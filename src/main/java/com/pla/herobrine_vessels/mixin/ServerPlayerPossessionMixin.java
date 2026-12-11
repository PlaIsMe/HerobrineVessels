package com.pla.herobrine_vessels.mixin;

import com.pla.herobrine_vessels.world.PlayerPossession;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerPossessionMixin {
    // Forge returns from die if any listener saved the player. The game-rule lookup
    // starts vanilla death handling after that return, before the kill packet.
    @Inject(method = "die", cancellable = true, require = 1,
            slice = @Slice(from = @At(value = "INVOKE", remap = false,
                    target = "Lnet/minecraftforge/common/CommonHooks;onLivingDeath(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)Z")),
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/GameRules;RULE_SHOWDEATHMESSAGES:Lnet/minecraft/world/level/GameRules$Key;"))
    private void possessOnLethalHit(DamageSource source, CallbackInfo ci) {
        if (PlayerPossession.tryReplaceDeath((ServerPlayer) (Object) this, source)) ci.cancel();
    }

    @Inject(method = "setCamera", at = @At("HEAD"), cancellable = true)
    private void keepPossessedCamera(Entity target, CallbackInfo ci) {
        if (!PlayerPossession.allowCameraChange((ServerPlayer) (Object) this, target)) ci.cancel();
    }
}
