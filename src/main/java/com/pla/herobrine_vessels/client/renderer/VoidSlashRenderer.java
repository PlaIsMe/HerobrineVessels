package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pla.herobrine_vessels.entity.VoidSlashEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public final class VoidSlashRenderer extends EntityRenderer<VoidSlashEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/void_slash.png");

    public VoidSlashRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(VoidSlashEntity entity,float entityYaw,float partialTick,PoseStack poseStack,@NotNull MultiBufferSource bufferSource,int packedLight) {
        // Custom programs draw after shaderpack composition in VoidSlashVfx.
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    public static void drawSlash(VoidSlashEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
        float pulse = 1.0F + Mth.sin((entity.tickCount + partialTick) * 0.65F) * 0.025F;
        poseStack.scale(pulse, pulse, pulse);
        float alpha = entity.getRenderAlpha(partialTick);
        surface(poseStack, bufferSource.getBuffer(VoidRenderTypes.SLASH), alpha, 0);
        surface(poseStack, bufferSource.getBuffer(VoidRenderTypes.GLOW), alpha, 0.025F);
        poseStack.pushPose();
        poseStack.translate(0, -0.025, -0.22);
        poseStack.scale(1.08F, 1, 1.14F);
        surface(poseStack, bufferSource.getBuffer(VoidRenderTypes.GLOW), alpha * 0.32F, 0);
        poseStack.popPose();
        poseStack.popPose();
    }

    private static void surface(PoseStack pose, VertexConsumer out, float alpha, float y) {
        vertex(pose, out, -4.25F, y, -2, 0, 0, alpha);
        vertex(pose, out, -4.25F, y, 2, 1, 0, alpha);
        vertex(pose, out, 4.25F, y, 2, 1, 1, alpha);
        vertex(pose, out, 4.25F, y, -2, 0, 1, alpha);
    }
    private static void vertex(PoseStack poses, VertexConsumer out, float x, float y, float z, float u, float v, float alpha) {
        out.vertex(poses.last().pose(), x, y, z).color(1, 1, 1, alpha).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(poses.last().normal(), 0, 1, 0).endVertex();
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull VoidSlashEntity entity) {
        return TEXTURE;
    }
}
