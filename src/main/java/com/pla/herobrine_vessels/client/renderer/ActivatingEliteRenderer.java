package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.annoyinglib.client.animation.RigClientAnimationState;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** Reuses the physical pose on a short, synchronized summon clock without offering a camera. */
public abstract class ActivatingEliteRenderer<T extends HerobrineMob> extends RigMobRenderer<T> {
    public ActivatingEliteRenderer(EntityRendererProvider.Context context) { super(context); }

    public static float poseTick(float tick) {
        if (tick <= 20) return tick * 1.5F;
        if (tick <= 44) return Mth.lerp((tick - 20) / 24, 30, 310);
        if (tick <= 54) return Mth.lerp((tick - 44) / 10, 310, 324);
        return Mth.lerp(Mth.clamp((tick - 54) / 6, 0, 1), 324, 346);
    }

    @Override public void render(T entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.isRealmActivation()) {
            RigClientAnimationState.withPose(entity, RigAnimationId.ELITE_PHASE_WORLD,
                    poseTick(entity.realmActivationElapsed() + partial),
                    () -> super.render(entity, yaw, partial, pose, buffers, light));
        } else if (entity.isElitePhaseTransition() && entity.elitePhaseElapsed() >= RigAnimationSpecs.ELITE_PHASE_SCENE_TICKS) {
            RigClientAnimationState.withPose(entity, RigAnimationId.ELITE_PHASE_WORLD, RigAnimationSpecs.ELITE_PHASE_SCENE_TICKS,
                    () -> super.render(entity, yaw, partial, pose, buffers, light));
        } else super.render(entity, yaw, partial, pose, buffers, light);
    }
}
