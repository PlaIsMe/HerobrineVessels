package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pla.annoyinglib.client.model.ModelRig;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

import java.util.Random;

final class GodDeathRays extends RenderLayer<HerobrineEntity, ModelRig<HerobrineEntity>> {
    // Unlit, alpha-blended vertex colors keep the outer crimson visible against daylight.
    static final RenderType TYPE = RayType.createRays();

    GodDeathRays(RenderLayerParent<HerobrineEntity, ModelRig<HerobrineEntity>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, HerobrineEntity god,
                       float swing, float amount, float partial, float age, float yaw, float pitch) {
        int ticks = god.dissolutionTicks();
        if (ticks <= 0 || ticks >= HerobrineEntity.DEATH_DURATION) return;
        float progress = (ticks + partial) / HerobrineEntity.DEATH_DURATION;
        float strength = Mth.sin(progress * Mth.PI);
        if (strength <= 0) return;
        HumanoidModel<?> rig = getParentModel();
        pose.pushPose();
        rig.body.translateAndRotate(pose);
        pose.translate(0, 6 / 16.0, 0); // Midpoint of the rig's twelve-pixel torso.
        VertexConsumer vertices = buffers.getBuffer(TYPE);
        Random pattern = new Random(432);
        for (int i = 0; i < 24; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(pattern.nextFloat() * 360 + age * .35F));
            pose.mulPose(Axis.XP.rotationDegrees(pattern.nextFloat() * 180 + age * .22F));
            pose.mulPose(Axis.YP.rotationDegrees(pattern.nextFloat() * 180));
            float length = (3.5F + pattern.nextFloat() * 5) * strength;
            float width = (.23F + pattern.nextFloat() * .31F) * strength;
            ray(vertices, pose.last().pose(), length, width, 255, 8, 35, (int)(220 * strength));
            ray(vertices, pose.last().pose(), length * .55F, width * .32F, 255, 116, 91, (int)(255 * strength));
            pose.popPose();
        }
        pose.popPose();
    }

    private static void ray(VertexConsumer out, Matrix4f pose, float length, float width,
                            int red, int green, int blue, int alpha) {
        out.vertex(pose, 0, 0, 0).color(red, green, blue, alpha).endVertex();
        out.vertex(pose, -width, length, 0).color(224, 0, 30, 0).endVertex();
        out.vertex(pose, width, length, 0).color(224, 0, 30, 0).endVertex();
        out.vertex(pose, 0, 0, 0).color(red, green, blue, alpha).endVertex();
    }

    private abstract static class RayType extends RenderType {
        private RayType(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling,
                        boolean sorted, Runnable setup, Runnable clear) {
            super(name, format, mode, size, crumbling, sorted, setup, clear);
        }

        static RenderType createRays() {
            return create("herobrine_death_rays", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                    8192, false, true, CompositeState.builder().setShaderState(POSITION_COLOR_SHADER)
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                            .setWriteMaskState(COLOR_WRITE).createCompositeState(false));
        }
    }
}
