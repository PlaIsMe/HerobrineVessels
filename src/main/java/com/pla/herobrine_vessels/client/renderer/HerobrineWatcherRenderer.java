package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.annoyinglib.client.model.ModelRig;
import com.pla.herobrine_vessels.entity.HerobrineWatcherEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class HerobrineWatcherRenderer extends RigMobRenderer<HerobrineWatcherEntity> {
    private static final ResourceLocation SKIN = ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "textures/entities/herobrine.png");
    private static final ResourceLocation EYES = ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "textures/entities/elite_herobrine_eye.png");
    public HerobrineWatcherRenderer(EntityRendererProvider.Context context) { super(context); addLayer(new Regalia(this)); }
    @Override public ResourceLocation getTextureLocation(HerobrineWatcherEntity entity) { return SKIN; }
    @Override protected boolean shouldShowName(HerobrineWatcherEntity entity) { return false; }
    private static final class Regalia extends RenderLayer<HerobrineWatcherEntity, ModelRig<HerobrineWatcherEntity>> {
        Regalia(HerobrineWatcherRenderer parent) { super(parent); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, HerobrineWatcherEntity entity,
                float swing, float amount, float partial, float age, float yaw, float pitch) {
            getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(EYES)), 15728880,
                    OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            pose.pushPose();
            ((HumanoidModel<HerobrineWatcherEntity>) getParentModel()).body.translateAndRotate(pose);
            HerobrineCapeCloth.render(pose, buffers, light, entity, age);
            pose.popPose();
        }
    }
}
