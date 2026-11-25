package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.annoyinglib.client.model.ModelRig;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Existing authored skin, emissive eyes and a gently articulated red cloth cape. */
public final class HerobrineRenderer extends RigMobRenderer<HerobrineEntity> {
    private static final ResourceLocation SKIN = ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "textures/entities/herobrine.png");
    private static final ResourceLocation EYES = ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "textures/entities/elite_herobrine_eye.png");
    private static final ResourceLocation CLOTH = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/white_concrete.png");

    public HerobrineRenderer(EntityRendererProvider.Context context) {
        super(context);
        addLayer(new Regalia(this));
    }

    @Override public ResourceLocation getTextureLocation(HerobrineEntity entity) { return SKIN; }
    @Override protected float getFlipDegrees(HerobrineEntity entity) { return 0; }

    @Override public void render(HerobrineEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.isInvisible()) return;
        // God flies sideways/backwards without turning his torso away from his casting target.
        entity.yBodyRotO = entity.yRotO;
        entity.yBodyRot = entity.getYRot();
        entity.yHeadRotO = entity.yRotO;
        entity.yHeadRot = entity.getYRot();
        if (entity.dissolutionTicks() > 0) {
            float progress = Math.min(1, (entity.dissolutionTicks() + partial) / HerobrineEntity.DEATH_DURATION);
            if (progress >= 1) return;
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(entity.tickCount * .15F) * progress * 8));
            super.render(entity, yaw, partial, pose, type -> new GodDissolution(buffers.getBuffer(type), progress), 15728880);
            pose.popPose();
            GodDissolution.rays(pose, buffers, progress, entity.tickCount + partial);
        } else super.render(entity, yaw, partial, pose, buffers, light);
    }

    private static final class Regalia extends RenderLayer<HerobrineEntity, ModelRig<HerobrineEntity>> {
        Regalia(HerobrineRenderer parent) { super(parent); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, HerobrineEntity entity,
                                     float swing, float amount, float partial, float age, float yaw, float pitch) {
            getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(EYES)), 15728880,
                    OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            pose.pushPose();
            // HumanoidModel and ModelRig refer to the same baked torso part.
            ((HumanoidModel<HerobrineEntity>) getParentModel()).body.translateAndRotate(pose);
            HerobrineCapeCloth.render(pose, buffers, light, entity, age);
            pose.popPose();
        }
    }
}
