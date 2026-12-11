package com.pla.herobrine_vessels.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.herobrine_vessels.client.renderer.VoidMobCutRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class VoidCutEntityRenderMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void vessels$voidCut(Entity entity, double x, double y, double z, float yaw, float partial,
                                PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (VoidMobCutRenderer.render(entity, x, y, z, yaw, partial, pose, buffers, light)) ci.cancel();
    }
}
