package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.annoyinglib.client.model.ModelRig;
import com.pla.herobrine_vessels.client.engine.EliteSpiritStage;
import com.pla.herobrine_vessels.entity.LowShadowHerobrineCloneEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;

/** Samples the rendered fist, including rig/root/entity transforms; it draws no geometry. */
public final class AssistanceHandAnchorLayer extends RenderLayer<LowShadowHerobrineCloneEntity, ModelRig<LowShadowHerobrineCloneEntity>> {
    public AssistanceHandAnchorLayer(RenderLayerParent<LowShadowHerobrineCloneEntity, ModelRig<LowShadowHerobrineCloneEntity>> parent) {
        super(parent);
    }

    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, LowShadowHerobrineCloneEntity entity,
                                 float swing, float amount, float partial, float age, float yaw, float pitch) {
        if (!EliteSpiritStage.rendering()) return;
        pose.pushPose();
        getParentModel().translateToHand(HumanoidArm.RIGHT, pose);
        // The rig's right fist spans x=-3..1 and y=0..6 model pixels.
        pose.translate(-1F/16F, 6.025F/16F, 0);
        EliteSpiritStage.captureHand(entity, pose.last().pose());
        pose.popPose();
    }
}
