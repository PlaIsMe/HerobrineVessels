package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.annoyinglib.client.animation.RigClientAnimationState;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.herobrine_vessels.entity.NullEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class NullRenderer extends ActivatingEliteRenderer<NullEntity> {

    public NullRenderer(Context context) {
        super(context);
        addLayer(new HerobrineEyesLayer<>(this));
    }

    @Override
    public void render(NullEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.isSkeletonCasting() && !entity.isElitePhaseTransition() && !entity.isRealmActivation()) {
            float elapsed = Math.min(entity.skeletonCastAge() + partial, RigAnimationSpecs.get(RigAnimationId.CAST_TOP).durationTicks());
            RigClientAnimationState.withPose(entity, RigAnimationId.CAST_TOP, elapsed,
                    () -> super.render(entity, yaw, partial, pose, buffers, light));
        } else {
            super.render(entity, yaw, partial, pose, buffers, light);
        }
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull NullEntity nullEntity) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/null.png");
    }
}
