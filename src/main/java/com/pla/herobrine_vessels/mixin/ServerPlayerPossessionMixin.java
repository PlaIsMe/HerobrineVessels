package com.pla.herobrine_vessels.mixin;

import com.pla.herobrine_vessels.world.PlayerPossession;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerPossessionMixin {
    @Inject(method="setCamera",at=@At("HEAD"),cancellable=true)
    private void keepPossessedCamera(Entity target, CallbackInfo ci) {
        if (!PlayerPossession.allowCameraChange((ServerPlayer)(Object)this,target)) ci.cancel();
    }
}
