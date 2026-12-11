package com.pla.herobrine_vessels.client.renderer;

import net.minecraft.util.FastColor.ARGB32;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pla.herobrine_vessels.client.model.ModelVacuumSlice;
import com.pla.herobrine_vessels.entity.VacuumSliceEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public final class VacuumSliceRenderer extends EntityRenderer<VacuumSliceEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/vacuum_slice.png");
    private static final RenderType RENDER_TYPE = RenderType.entityTranslucentEmissive(TEXTURE);
    private final ModelVacuumSlice model = new ModelVacuumSlice();

    public VacuumSliceRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(VacuumSliceEntity entity,float entityYaw,float partialTick,PoseStack poseStack,@NotNull MultiBufferSource bufferSource,int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
        float pulse = 1.0F + Mth.sin((entity.tickCount + partialTick) * 0.65F) * 0.025F;
        poseStack.scale(pulse, pulse, pulse);
        VertexConsumer consumer = bufferSource.getBuffer(RENDER_TYPE);
        this.model.renderToBuffer(poseStack,consumer,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY, ARGB32.color((int) (255 * (entity.getRenderAlpha(partialTick))), (int) (255 * (1.0F)), (int) (255 * (1.0F)), (int) (255 * (1.0F))));
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull VacuumSliceEntity entity) {
        return TEXTURE;
    }
}
