package com.pla.herobrine_vessels.client.engine;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.pla.herobrine_vessels.mixin.client.TransformationCompositeStateAccessor;
import com.pla.herobrine_vessels.mixin.client.TransformationRenderTypeAccessor;
import com.pla.herobrine_vessels.mixin.client.TransformationTextureStateAccessor;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import org.joml.Vector3f;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Captures native vertices for possession fades and projected realm reflections. */
final class TransformationBufferSource implements MultiBufferSource, AutoCloseable {
    private static final ArrayDeque<ByteBufferBuilder> AVAILABLE = new ArrayDeque<>();

    private final MultiBufferSource delegate;
    private final float alpha;
    private final float pulse;
    private final Vector3f floorNormal;
    private final float floorDistance;
    private final Map<RenderType, Batch> batches = new LinkedHashMap<>();

    TransformationBufferSource(MultiBufferSource delegate, float alpha, float pulse) {
        this(delegate, alpha, pulse, null, 0);
    }

    TransformationBufferSource(MultiBufferSource delegate, float alpha, float pulse, Vector3f floorNormal, float floorDistance) {
        this.delegate = delegate;
        this.floorNormal = floorNormal;
        this.floorDistance = floorDistance;
        this.alpha = Mth.clamp(alpha, 0.0F, 1.0F);
        this.pulse = pulse;
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        if (type.format() == DefaultVertexFormat.NEW_ENTITY && type instanceof TransformationRenderTypeAccessor accessor) {
            RenderStateShard.EmptyTextureStateShard state = ((TransformationCompositeStateAccessor) (Object) accessor.herobrineVessels$state()).herobrineVessels$textureState();
            Optional<ResourceLocation> texture = ((TransformationTextureStateAccessor) state).herobrineVessels$texture();
            if (texture.isPresent()) type = BlendRenderType.forTexture(texture.get());
        }
        // Sodium can write packed vertices directly into the standard Minecraft builder.
        return batches.computeIfAbsent(type, Batch::new).writer();
    }

    @Override
    public void close() {
        try {
            batches.forEach(this::appendBatch);
        } finally {
            for (Batch batch : batches.values()) {
                batch.storage().clear();
                if (AVAILABLE.size() < 32) AVAILABLE.addLast(batch.storage());
                else batch.storage().close();
            }
            batches.clear();
        }
    }

    private record Batch(ByteBufferBuilder storage, BufferBuilder writer) {
        private Batch(RenderType type) {
            this(acquireStorage(), type);
        }

        private Batch(ByteBufferBuilder storage, RenderType type) {
            this(storage, new BufferBuilder(storage, type.mode(), type.format()));
        }
    }

    private static ByteBufferBuilder acquireStorage() {
        ByteBufferBuilder reused = AVAILABLE.pollFirst();
        return reused == null ? new ByteBufferBuilder(4096) : reused;
    }

    private void appendBatch(RenderType type, Batch batch) {
        try (MeshData mesh = batch.writer().build()) {
            if (mesh == null) return;
            VertexFormat format = mesh.drawState().format();
            // The fading duplicate has no depth for foil passes, which also have no vertex alpha.
            if (!format.contains(VertexFormatElement.COLOR)) return;
            ByteBuffer vertices = mesh.vertexBuffer().order(ByteOrder.nativeOrder());
            // Keep the original world buffers in charge of sorting, depth, and upload.
            VertexConsumer target = delegate.getBuffer(type);
            int stride = format.getVertexSize();
            // The destination duplicates each line vertex again when it completes the vertex.
            if (type.mode() == VertexFormat.Mode.LINES || type.mode() == VertexFormat.Mode.LINE_STRIP) stride *= 2;
            float red = 1.0F - 0.25F * pulse;
            float green = 1.0F - 0.65F * pulse;
            float blue = 1.0F - 0.08F * pulse;
            for (int vertex = 0; vertex < vertices.limit(); vertex += stride) {
                for (VertexFormatElement element : format.getElements()) {
                    int offset = vertex + format.getOffset(element);
                    switch (element.usage()) {
                        case POSITION -> {
                            float x = vertices.getFloat(offset), y = vertices.getFloat(offset + 4), z = vertices.getFloat(offset + 8);
                            if (floorNormal != null) {
                                float denominator = floorNormal.x * x + floorNormal.y * y + floorNormal.z * z;
                                float scale = denominator < -0.0001F ? floorDistance / denominator : 0;
                                x *= scale;
                                y *= scale;
                                z *= scale;
                            }
                            target.addVertex(x, y, z);
                        }
                        case COLOR -> target.setColor(color(vertices, offset, red), color(vertices, offset + 1, green),
                                color(vertices, offset + 2, blue), color(vertices, offset + 3, alpha));
                        case UV -> {
                            switch (element.index()) {
                                case 0 -> target.setUv(vertices.getFloat(offset), vertices.getFloat(offset + 4));
                                case 1 -> target.setUv1(Short.toUnsignedInt(vertices.getShort(offset)), Short.toUnsignedInt(vertices.getShort(offset + 2)));
                                case 2 -> target.setUv2(Short.toUnsignedInt(vertices.getShort(offset)), Short.toUnsignedInt(vertices.getShort(offset + 2)));
                            }
                        }
                        case NORMAL -> target.setNormal(vertices.get(offset) / 127.0F, vertices.get(offset + 1) / 127.0F, vertices.get(offset + 2) / 127.0F);
                        default -> { }
                    }
                }
            }
        }
    }

    private static int color(ByteBuffer vertices, int offset, float factor) {
        return (int) (Byte.toUnsignedInt(vertices.get(offset)) * factor);
    }

    private static final class BlendRenderType extends RenderType {
        private static final Map<ResourceLocation, RenderType> CACHE = new HashMap<>();

        private BlendRenderType() {
            super("herobrine_transform_unused", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256,
                    false, true, () -> {}, () -> {});
        }

        private static RenderType forTexture(ResourceLocation texture) {
            // No depth writes: both models can blend at coincident surfaces without one hiding the other.
            return CACHE.computeIfAbsent(texture, location -> create("herobrine_transformation", DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS, 256, false, true, CompositeState.builder()
                            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                            .setTextureState(new TextureStateShard(location, false, false))
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY)
                            .setWriteMaskState(COLOR_WRITE).createCompositeState(false)));
        }
    }
}
