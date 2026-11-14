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
    private static final ResourceLocation SKIN = new ResourceLocation("herobrine_vessels", "textures/entities/herobrine.png");
    private static final ResourceLocation EYES = new ResourceLocation("herobrine_vessels", "textures/entities/elite_herobrine_eye.png");
    private static final ResourceLocation CLOTH = new ResourceLocation("minecraft", "textures/block/white_concrete.png");

    public HerobrineRenderer(EntityRendererProvider.Context context) {
        super(context);
        addLayer(new Regalia(this));
    }

    @Override public ResourceLocation getTextureLocation(HerobrineEntity entity) { return SKIN; }

    @Override public void render(HerobrineEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.phase() < 0) return;
        // God flies sideways/backwards without turning his torso away from his casting target.
        entity.yBodyRotO = entity.yRotO;
        entity.yBodyRot = entity.getYRot();
        entity.yHeadRotO = entity.yRotO;
        entity.yHeadRot = entity.getYRot();
        super.render(entity, yaw, partial, pose, buffers, light);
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
            pose.translate(0, 0.03, 0.16);
            float motion = (float) Math.min(1, entity.position().subtract(entity.xOld, entity.yOld, entity.zOld).length() * 3);
            pose.mulPose(Axis.XP.rotationDegrees(18 + motion * 18 + Mth.sin(age * 0.065F) * 5));
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(age * 0.045F) * 5));
            VertexConsumer vertex = buffers.getBuffer(RenderType.entityCutout(CLOTH));
            for (int segment = 0; segment < 4; segment++) {
                pose.mulPose(Axis.XP.rotationDegrees(5 + Mth.sin(age * 0.09F - segment * 0.65F) * 4));
                float topWidth = 0.28F + segment * 0.018F;
                float bottomWidth = topWidth + 0.018F;
                // Near-black lining and hem, with a plain dark-crimson outer cloth.
                panel(vertex, pose, topWidth, bottomWidth, 0, 1, 0, 0.27F, -0.002F, 31, 7, 10, true, light);
                panel(vertex, pose, topWidth, bottomWidth, 0, 1, 0, 0.27F, 0.002F, 22, 8, 10, false, light);
                float top = segment == 0 ? 0.025F : 0;
                float bottom = segment == 3 ? 0.245F : 0.27F;
                panel(vertex, pose, topWidth, bottomWidth, 0.045F, 0.35F, top, bottom, 0.003F, 85, 11, 15, false, light);
                panel(vertex, pose, topWidth, bottomWidth, 0.35F, 0.65F, top, bottom, 0.003F, 107, 15, 19, false, light);
                panel(vertex, pose, topWidth, bottomWidth, 0.65F, 0.955F, top, bottom, 0.003F, 79, 9, 13, false, light);
                pose.translate(0, 0.27, 0);
            }
            pose.popPose();
        }
        private static void panel(VertexConsumer v, PoseStack pose, float topWidth, float bottomWidth,
                                  float left, float right, float top, float bottom, float z,
                                  int red, int green, int blue, boolean inside, int light) {
            float upper = Mth.lerp(top / 0.27F, topWidth, bottomWidth);
            float lower = Mth.lerp(bottom / 0.27F, topWidth, bottomWidth);
            float a = inside ? right : left, b = inside ? left : right;
            float normal = inside ? -1 : 1;
            corner(v, pose, (a * 2 - 1) * upper, top, z, a, top, red, green, blue, normal, light);
            corner(v, pose, (b * 2 - 1) * upper, top, z, b, top, red, green, blue, normal, light);
            corner(v, pose, (b * 2 - 1) * lower, bottom, z, b, bottom, red, green, blue, normal, light);
            corner(v, pose, (a * 2 - 1) * lower, bottom, z, a, bottom, red, green, blue, normal, light);
        }
        private static void corner(VertexConsumer v, PoseStack pose, float x, float y, float z, float u, float texV,
                                   int red, int green, int blue, float normal, int light) {
            v.vertex(pose.last().pose(), x, y, z).color(red,green,blue,255).uv(u,texV)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.last().normal(),0,0,normal).endVertex();
        }
    }
}
