package com.pla.herobrine_vessels.client.renderer;

import net.minecraft.util.FastColor.ARGB32;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.VesselColossusEntity;
import com.pla.herobrine_vessels.client.model.VesselAnimationModel;
import com.pla.herobrine_vessels.client.model.VesselColossusModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** Native Java playback of the credited Blockbench model and stomp animation. */
public final class VesselColossusRenderer extends EntityRenderer<VesselColossusEntity> {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[4];
    private final VesselAnimationModel model = new VesselAnimationModel(VesselColossusModel.createRoot(), VesselColossusModel.ANIMATION);
    private final Vector3f impactFoot = VesselColossusModel.impactFoot(model);
    static {
        for (int i = 0; i < 4; i++) TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID,
                "textures/entities/vessel_colossus_" + (i + 1) + ".png");
    }

    public VesselColossusRenderer(EntityRendererProvider.Context context) { super(context); }
    @Override public ResourceLocation getTextureLocation(VesselColossusEntity entity) {
        float age = entity.age(0);
        return TEXTURES[age < 28 ? 0 : age < 32 ? 1 : age < 36 ? 2 : 3];
    }
    @Override public boolean shouldRender(VesselColossusEntity entity, Frustum frustum, double x, double y, double z) {
        return entity.shouldRenderAtSqrDistance(entity.distanceToSqr(x, y, z))
                && frustum.isVisible(entity.getBoundingBox().inflate(40, 48, 40));
    }

    @Override public void render(VesselColossusEntity entity, float yaw, float partialTick, PoseStack stack,
                                 MultiBufferSource buffers, int light) {
        float age = entity.age(partialTick);
        float alpha = Mth.clamp(age / 5, 0, 1) * Mth.clamp((VesselColossusEntity.LIFETIME - age) / 20, 0, 1);
        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        stack.translate(-impactFoot.x, -impactFoot.y, -impactFoot.z);
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity)));
        model.pose(Math.min(4, age / 20));
        model.renderToBuffer(stack, out, 0xF000F0, OverlayTexture.NO_OVERLAY, ARGB32.color((int) (255 * (alpha)), (int) (255 * (1)), (int) (255 * (1)), (int) (255 * (1))));
        stack.popPose();
    }
}
