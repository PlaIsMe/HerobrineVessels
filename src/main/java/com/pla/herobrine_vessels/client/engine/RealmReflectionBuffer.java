package com.pla.herobrine_vessels.client.engine;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Projects the mirrored model onto the floor after native vertex capture. */
final class RealmReflectionBuffer implements MultiBufferSource, AutoCloseable {
    private final TransformationBufferSource capture;

    RealmReflectionBuffer(MultiBufferSource delegate, float alpha, Matrix4f view, float floorY) {
        Vector3f normal = view.transformDirection(new Vector3f(0, 1, 0)).normalize();
        float distance = normal.dot(view.transformPosition(new Vector3f(0, floorY, 0)));
        capture = new TransformationBufferSource(delegate, alpha, 0, normal, distance);
    }

    @Override public VertexConsumer getBuffer(RenderType type) { return capture.getBuffer(type); }
    @Override public void close() { capture.close(); }
}
