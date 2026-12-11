package com.pla.herobrine_vessels.client.engine;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.pla.herobrine_vessels.client.renderer.VoidRenderTypes;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

/** Original native-buffer mesh capture and plane clipping shared by temporary terrain and living models. */
public final class VoidCutMesh {
    private VoidCutMesh() {}
    public record Face(RenderType type, List<Vertex> vertices) {}
    public record Mesh(List<Face> upper, List<Face> lower, List<Face> upperCaps, List<Face> lowerCaps) {
        public Mesh(List<Face> upper, List<Face> lower) {
            this(select(upper, false), select(lower, false), select(upper, true), select(lower, true));
        }
        private static List<Face> select(List<Face> faces, boolean caps) {
            return faces.stream().filter(f -> (f.type == VoidRenderTypes.CUT) == caps).toList();
        }
        public List<Face> upper(boolean caps) { return caps ? upperCaps : upper; }
        public List<Face> lower(boolean caps) { return caps ? lowerCaps : lower; }
    }
    public record Vertex(Vec3 point, float u, float v, float r, float g, float b, float a, Vec3 normal, int light) {
        Vertex between(Vertex other, double amount) {
            float t = (float) amount;
            return new Vertex(point.lerp(other.point, amount), Mth.lerp(t, u, other.u), Mth.lerp(t, v, other.v),
                    Mth.lerp(t, r, other.r), Mth.lerp(t, g, other.g), Mth.lerp(t, b, other.b), Mth.lerp(t, a, other.a), normal, light);
        }
    }

    public static void split(RenderType type, List<Vertex> input, Vec3 normal, List<Face> upper, List<Face> lower) {
        boolean above = false, below = false;
        for (Vertex vertex : input) {
            double distance = vertex.point.dot(normal);
            above |= distance > 1.0E-8;
            below |= distance < -1.0E-8;
        }
        if (!below) {
            upper.add(new Face(type, input));
            if (!above) lower.add(new Face(type, input));
            return;
        }
        if (!above) { lower.add(new Face(type, input)); return; }
        List<Vertex> a = clip(input, normal, 1), b = clip(input, normal, -1);
        if (a.size() >= 3) upper.add(new Face(type, a));
        if (b.size() >= 3) lower.add(new Face(type, b));
    }

    private static List<Vertex> clip(List<Vertex> polygon, Vec3 normal, int sign) {
        List<Vertex> result = new ArrayList<>(6);
        Vertex previous = polygon.get(polygon.size() - 1);
        double before = previous.point.dot(normal) * sign;
        for (Vertex current : polygon) {
            double after = current.point.dot(normal) * sign;
            if ((before >= 0) != (after >= 0)) result.add(previous.between(current, before / (before - after)));
            if (after >= 0) result.add(current);
            previous = current; before = after;
        }
        return result;
    }

    public static void draw(List<Face> faces, PoseStack.Pose pose, MultiBufferSource buffers) {
        draw(faces, pose, buffers, false);
    }

    public static void draw(List<Face> faces, PoseStack.Pose pose, MultiBufferSource buffers, boolean caps) {
        for (Face face : faces) {
            if ((face.type == VoidRenderTypes.CUT) != caps) continue;
            VertexConsumer target = buffers.getBuffer(face.type);
            if (face.type.mode() == VertexFormat.Mode.QUADS && face.vertices.size() == 4) {
                for (Vertex vertex : face.vertices) emit(target, pose, vertex, caps);
                continue;
            }
            // Fan-triangulate clipped polygons; repeated final vertex represents a triangle in the QUADS stream.
            for (int i = 1; i < face.vertices.size() - 1; i++) {
                emit(target, pose, face.vertices.get(0), caps);
                emit(target, pose, face.vertices.get(i), caps);
                emit(target, pose, face.vertices.get(i + 1), caps);
                if (face.type.mode() == VertexFormat.Mode.QUADS) emit(target, pose, face.vertices.get(i + 1), caps);
            }
        }
    }

    private static void emit(VertexConsumer target, PoseStack.Pose pose, Vertex v, boolean cap) {
        // A cut on an existing block face must not compete with that face's shaderpack depth.
        double offset = cap ? 0.001 : 0;
        target.vertex(pose.pose(), (float) (v.point.x + v.normal.x * offset),
                        (float) (v.point.y + v.normal.y * offset), (float) (v.point.z + v.normal.z * offset))
                .color(v.r, v.g, v.b, v.a).uv(v.u, v.v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(v.light)
                .normal(pose.normal(), (float) v.normal.x, (float) v.normal.y, (float) v.normal.z).endVertex();
    }

    /** Vanilla native builders also implement the packed writer supplied by Rubidium/Embeddium. */
    public static final class Capture implements MultiBufferSource, AutoCloseable {
        private static final ArrayDeque<BufferBuilder> AVAILABLE = new ArrayDeque<>();
        private final Map<RenderType, BufferBuilder> batches = new LinkedHashMap<>();
        @Override public VertexConsumer getBuffer(RenderType type) {
            return batches.computeIfAbsent(type, t -> {
                BufferBuilder builder = AVAILABLE.pollFirst();
                if (builder == null) builder = new BufferBuilder(4096);
                builder.begin(t.mode(), t.format());
                return builder;
            });
        }
        public void clip(Vec3 normal, List<Face> upper, List<Face> lower) {
            for (Face face : finish()) split(face.type, face.vertices, normal, upper, lower);
        }
        public List<Face> finish() {
            List<Face> faces = new ArrayList<>();
            for (var batch : batches.entrySet()) {
                BufferBuilder.RenderedBuffer rendered = batch.getValue().endOrDiscardIfEmpty();
                if (rendered == null) continue;
                try {
                    RenderType type = batch.getKey();
                    if (type.mode() != VertexFormat.Mode.QUADS && type.mode() != VertexFormat.Mode.TRIANGLES) continue;
                    int count = type.mode() == VertexFormat.Mode.TRIANGLES ? 3 : 4;
                    ByteBuffer bytes = rendered.vertexBuffer().order(ByteOrder.nativeOrder());
                    // Shader renderers can extend the builder's layout beyond the RenderType declaration.
                    // Decode the completed buffer's actual stride, including those extra attributes.
                    VertexFormat format = rendered.drawState().format();
                    int stride = format.getVertexSize();
                    int vertexBytes = rendered.drawState().vertexCount() * stride;
                    for (int base = 0; base + stride * count <= vertexBytes; base += stride * count) {
                        List<Vertex> vertices = new ArrayList<>(count);
                        for (int i = 0; i < count; i++) vertices.add(read(bytes, base + i * stride, format));
                        if (faces.size() >= 32000) throw new IllegalStateException("Void cut mesh exceeds face budget");
                        faces.add(new Face(type, vertices));
                    }
                } finally { rendered.release(); }
            }
            return faces;
        }
        private static Vertex read(ByteBuffer b, int base, VertexFormat format) {
            Vec3 p = Vec3.ZERO, n = new Vec3(0, 1, 0);
            float r = 1, g = 1, blue = 1, a = 1, u = 0, v = 0;
            int light = 15728880;
            for (int i = 0; i < format.getElements().size(); i++) {
                var element = format.getElements().get(i);
                int at = base + format.getOffset(i);
                switch (element.getUsage()) {
                    case POSITION -> p = new Vec3(b.getFloat(at), b.getFloat(at + 4), b.getFloat(at + 8));
                    case NORMAL -> n = new Vec3(b.get(at) / 127F, b.get(at + 1) / 127F, b.get(at + 2) / 127F);
                    case COLOR -> { r = (b.get(at) & 255) / 255F; g = (b.get(at + 1) & 255) / 255F; blue = (b.get(at + 2) & 255) / 255F; a = (b.get(at + 3) & 255) / 255F; }
                    case UV -> {
                        if (element.getIndex() == 0) { u = b.getFloat(at); v = b.getFloat(at + 4); }
                        else if (element.getIndex() == 2) light = Short.toUnsignedInt(b.getShort(at)) | Short.toUnsignedInt(b.getShort(at + 2)) << 16;
                    }
                    default -> { }
                }
            }
            return new Vertex(p, u, v, r, g, blue, a, n, light);
        }
        @Override public void close() {
            for (BufferBuilder builder : batches.values()) {
                if (builder.building()) {
                    var remaining = builder.endOrDiscardIfEmpty();
                    if (remaining != null) remaining.release();
                }
                builder.unsetDefaultColor();
                AVAILABLE.addLast(builder);
            }
            batches.clear();
        }
    }

}
