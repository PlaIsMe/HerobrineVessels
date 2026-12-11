package com.pla.herobrine_vessels.client.renderer;

import net.minecraft.util.FastColor.ARGB32;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import com.mojang.math.Axis;
import com.pla.herobrine_vessels.client.model.ModelHerobrineDragon;
import com.pla.herobrine_vessels.entity.HerobrineDragonEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class HerobrineDragonRenderer extends MobRenderer<HerobrineDragonEntity, ModelHerobrineDragon> {
    private static final ResourceLocation BODY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/herobrine_dragon/body.png");
    private static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/herobrine_dragon/glow.png");

    public HerobrineDragonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ModelHerobrineDragon(ctx.bakeLayer(ModelHerobrineDragon.LAYER_LOCATION)), 2.0F);
        addLayer(new GlowLayer(this));
    }

    @Override
    public void render(HerobrineDragonEntity dragon, float yaw, float partial, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        if (!dragon.isDeadOrDying()) {
            super.render(dragon, yaw, partial, pose, buffers, light);
            return;
        }
        float progress = Mth.clamp((dragon.deathTime + partial) / HerobrineDragonEntity.DEATH_DURATION, 0, 1);
        // Only model quads pass through fragmentation. Ray triangles use the original buffer.
        super.render(dragon, yaw, partial, pose,
                type -> new GodDissolution(buffers.getBuffer(type), progress, 235, 70, 255), 15728880);
        renderDeathRays(pose, buffers, progress);
    }

    private static void renderDeathRays(PoseStack pose, MultiBufferSource buffers, float progress) {
        float fade = 1 - Mth.clamp((progress - .75F) / .25F, 0, 1);
        RandomSource random = RandomSource.create(432L);
        VertexConsumer out = buffers.getBuffer(RenderType.lightning());
        pose.pushPose();
        pose.translate(0, 1.2, 0);
        // Vanilla dragon's white-to-purple triangular burst, shortened for this summon.
        for (int i = 0; i < (progress + progress * progress) * 30; i++) {
            pose.pushPose();
            pose.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360));
            pose.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360));
            pose.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360 + progress * 90));
            float length = (2 + random.nextFloat() * 5) * Math.min(1, progress * 4);
            float width = .15F + random.nextFloat() * .5F;
            Matrix4f matrix = pose.last().pose();
            float[][] tips = {{-.866F * width, -.5F * width}, {.866F * width, -.5F * width}, {0, width}};
            for (int side = 0; side < 3; side++) {
                float[] a = tips[side], b = tips[(side + 1) % 3];
                out.addVertex(matrix, 0, 0, 0).setColor(255, 255, 255, (int)(255 * fade));
                out.addVertex(matrix, a[0], length, a[1]).setColor(255, 0, 255, 0);
                out.addVertex(matrix, b[0], length, b[1]).setColor(255, 0, 255, 0);
            }
            pose.popPose();
        }
        pose.popPose();
    }

    @Override
    public boolean shouldRender(@NotNull HerobrineDragonEntity dragon, @NotNull Frustum frustum,
                                double camX, double camY, double camZ) {
        return super.shouldRender(dragon, frustum, camX, camY, camZ);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull HerobrineDragonEntity dragon) {
        return BODY_TEXTURE;
    }

    @Override
    protected void setupRotations(@NotNull HerobrineDragonEntity dragon, @NotNull PoseStack ps,
                                  float ageInTicks, float yaw, float partialTicks, float scale) {
        super.setupRotations(dragon, ps, ageInTicks, yaw, partialTicks, scale);

        var animator = dragon.getAnimator();
        if (animator != null) {
            ps.translate(animator.getModelOffsetX(), animator.getModelOffsetY(), animator.getModelOffsetZ());
            ps.translate(0, 1.5, 0.5);
            ps.mulPose(Axis.XP.rotationDegrees(animator.getModelPitch(partialTicks)));
            ps.translate(0, -1.5, -0.5);
        }
    }

    @Override
    protected float getFlipDegrees(@NotNull HerobrineDragonEntity entity) {
        return 0;
    }

    private static class GlowLayer extends RenderLayer<HerobrineDragonEntity, ModelHerobrineDragon> {
        public GlowLayer(HerobrineDragonRenderer parent) {
            super(parent);
        }

        @Override
        public void render(@NotNull PoseStack ps, @NotNull MultiBufferSource buffer, int light,
                           @NotNull HerobrineDragonEntity dragon,
                           float limbSwing, float limbSwingAmount, float partialTicks,
                           float ageInTicks, float netHeadYaw, float headPitch) {
            if (dragon.deathTime > 0) return;

            // Simple glow
            RenderType type = RenderType.eyes(GLOW_TEXTURE);
            getParentModel().renderToBuffer(ps, buffer.getBuffer(type), light, OverlayTexture.NO_OVERLAY, ARGB32.color((int) (255 * (1f)), (int) (255 * (1f)), (int) (255 * (1f)), (int) (255 * (1f))));
        }
    }

}
