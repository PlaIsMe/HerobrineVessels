package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** A ten-by-sixteen pixel cape: restrained cloth bend, square pixels and a straight hem. */
public final class HerobrineCapeCloth {
    private static final ResourceLocation CLOTH = ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
    private static final int ROWS = 16, COLUMNS = 10;
    private static final String[] PIXELS = {
            "1122222111", "1233432211", "1234533211", "1224533211",
            "1223432111", "1234432211", "1235433211", "1234533211",
            "1224532211", "1223432111", "1234432211", "1235433211",
            "1234533211", "1224532211", "1223432111", "1122222111"
    };
    private static final int[] RED = {48, 67, 88, 111, 137, 154};

    public static void render(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity entity, float age) {
        pose.translate(0, .035, .16);
        float motion = (float) Math.min(1, entity.position().subtract(entity.xOld, entity.yOld, entity.zOld).length() * 3);
        pose.mulPose(Axis.XP.rotationDegrees(10 + motion * 25 + Mth.sin(age * .045F) * 1.5F));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(age * .035F) * 1.5F));
        VertexConsumer vertex = buffers.getBuffer(RenderType.entityCutout(CLOTH));
        renderCloth(pose, vertex, light, age, motion);
    }

    /** The item uses this same palette and mesh, without the wearer's wind/movement. */
    public static void renderItem(PoseStack pose, MultiBufferSource buffers, int light, boolean foil) {
        VertexConsumer vertex = ItemRenderer.getFoilBufferDirect(
                buffers, RenderType.entityCutout(CLOTH), true, foil);
        renderCloth(pose, vertex, light, 0, 0);
    }

    private static void renderCloth(PoseStack pose, VertexConsumer vertex, int light, float age, float motion) {
        for (int row = 0; row < ROWS; row++) for (int column = 0; column < COLUMNS; column++) {
            float u0 = (float) column / COLUMNS, u1 = (float) (column + 1) / COLUMNS;
            float v0 = (float) row / ROWS, v1 = (float) (row + 1) / ROWS;
            Vec3 a = point(u0, v0, age, motion), b = point(u1, v0, age, motion);
            Vec3 c = point(u1, v1, age, motion), d = point(u0, v1, age, motion);
            Vec3 normal = b.subtract(a).cross(d.subtract(a)).normalize();
            int red = RED[PIXELS[row].charAt(column) - '0'];
            corner(vertex, pose, a, u0, v0, normal, false, red, light);
            corner(vertex, pose, b, u1, v0, normal, false, red, light);
            corner(vertex, pose, c, u1, v1, normal, false, red, light);
            corner(vertex, pose, d, u0, v1, normal, false, red, light);
            normal = normal.scale(-1);
            corner(vertex, pose, d, u0, v1, normal, true, red, light);
            corner(vertex, pose, c, u1, v1, normal, true, red, light);
            corner(vertex, pose, b, u1, v0, normal, true, red, light);
            corner(vertex, pose, a, u0, v0, normal, true, red, light);
        }
    }

    private static Vec3 point(float u, float v, float age, float motion) {
        float z = .08F * v * v + Mth.sin(age * .055F - v * 2) * v * v * (.008F + motion * .025F);
        return new Vec3((u * 2 - 1) * .3125F, v, z);
    }

    private static void corner(VertexConsumer vertex, PoseStack pose, Vec3 point, float u, float v,
                               Vec3 normal, boolean lining, int red, int light) {
        if (lining) red = red * 2 / 3;
        int green = 4, blue = 6;
        vertex.vertex(pose.last().pose(), (float) point.x, (float) point.y, (float) point.z + (lining ? -.001F : .001F))
                .color(red, green, blue, 255).uv(.5F, .5F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.last().normal(), (float) normal.x, (float) normal.y, (float) normal.z).endVertex();
    }
}
