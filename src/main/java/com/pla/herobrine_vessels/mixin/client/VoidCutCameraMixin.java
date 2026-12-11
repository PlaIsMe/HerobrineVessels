package com.pla.herobrine_vessels.mixin.client;

import com.pla.herobrine_vessels.client.engine.VoidCutCamera;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class VoidCutCameraMixin {
    @Inject(method = "setup", at = @At("TAIL"))
    private void vessels$followCut(BlockGetter level, Entity entity, boolean detached,
                                   boolean mirrored, float partialTick, CallbackInfo ci) {
        VoidCutCamera.apply((Camera) (Object) this, partialTick);
    }
}
