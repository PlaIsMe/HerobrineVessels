package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pla.annoyinglib.client.model.ModelRig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.Mob;

/** Closes the inside edges of the hood's two stepped cutouts. */
final class EliteHoodEdgeLayer<T extends Mob> extends RenderLayer<T, ModelRig<T>> {
    private static final float OUTER_X = 4.5F;
    private static final float INNER_X = 3.375F;
    private static final float TOP = -8.5F;
    private static final float STEP = -7.375F;

    EliteHoodEdgeLayer(RenderLayerParent<T, ModelRig<T>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity,
                       float swing, float amount, float partial, float age, float yaw, float pitch) {
        if (entity.isInvisible() || getParentModel().young || !getParentModel().getHead().visible) return;
        VertexConsumer vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(entity)));
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0);
        pose.pushPose();
        getParentModel().getHead().translateAndRotate(pose);
        edge(pose.last(), vertices, -1, 41, light, overlay);
        edge(pose.last(), vertices, 1, 46, light, overlay);
        pose.popPose();
    }

    private static void edge(PoseStack.Pose pose, VertexConsumer vertices, int side, float u, int light, int overlay) {
        float inner = side * INNER_X;
        float outer = side * OUTER_X;
        // Sample the adjacent opaque column of the hood top for both interior faces.
        vertex(pose, vertices, inner, TOP, -4.5F, u, 8, side, 0, light, overlay);
        vertex(pose, vertices, inner, STEP, -4.5F, u + 1, 8, side, 0, light, overlay);
        vertex(pose, vertices, inner, STEP, 4.5F, u + 1, 0, side, 0, light, overlay);
        vertex(pose, vertices, inner, TOP, 4.5F, u, 0, side, 0, light, overlay);

        vertex(pose, vertices, inner, STEP, -4.5F, u, 8, 0, -1, light, overlay);
        vertex(pose, vertices, outer, STEP, -4.5F, u + 1, 8, 0, -1, light, overlay);
        vertex(pose, vertices, outer, STEP, 4.5F, u + 1, 0, 0, -1, light, overlay);
        vertex(pose, vertices, inner, STEP, 4.5F, u, 0, 0, -1, light, overlay);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer vertices, float x, float y, float z,
                               float u, float v, float normalX, float normalY, int light, int overlay) {
        vertices.vertex(pose.pose(), x / 16, y / 16, z / 16).color(255, 255, 255, 255).uv(u / 64, v / 64)
                .overlayCoords(overlay).uv2(light).normal(pose.normal(), normalX, normalY, 0).endVertex();
    }
}
