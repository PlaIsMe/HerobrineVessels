package com.pla.herobrine_vessels.client.engine;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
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

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Local to the two transformation draws; ordinary NPC rendering never passes through this buffer. */
final class TransformationBufferSource implements MultiBufferSource, AutoCloseable {
    // Transformation draws run sequentially on the render thread. Reuse their native storage.
    private static final ArrayDeque<BufferBuilder> AVAILABLE = new ArrayDeque<>();

    private final MultiBufferSource delegate;
    private final float alpha;
    private final float pulse;
    private final Map<RenderType, BufferBuilder> batches = new LinkedHashMap<>();

    TransformationBufferSource(MultiBufferSource delegate, float alpha, float pulse) {
        this.delegate = delegate;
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
        return batches.computeIfAbsent(type, key -> {
            BufferBuilder builder = AVAILABLE.pollFirst();
            if (builder == null) builder = new BufferBuilder(4096);
            builder.begin(key.mode(), key.format());
            return builder;
        });
    }

    @Override
    public void close() {
        try {
            batches.forEach(this::appendBatch);
        } finally {
            for (BufferBuilder builder : batches.values()) {
                if (builder.building()) {
                    BufferBuilder.RenderedBuffer unfinished = builder.endOrDiscardIfEmpty();
                    if (unfinished != null) unfinished.release();
                }
                builder.unsetDefaultColor();
                AVAILABLE.addLast(builder);
            }
            batches.clear();
        }
    }

    private void appendBatch(RenderType type, BufferBuilder builder) {
        BufferBuilder.RenderedBuffer rendered = builder.endOrDiscardIfEmpty();
        if (rendered == null) return;
        try {
            ByteBuffer vertices = rendered.vertexBuffer().order(ByteOrder.nativeOrder());
            tintVertices(type.format(), vertices);
            // Let the world retain ownership of depth, sorting, and when the batch is drawn.
            VertexConsumer target = delegate.getBuffer(type);
            if (target instanceof BufferBuilder destination) {
                destination.putBulkData(vertices);
            } else {
                replayVertices(target, type.format(), vertices);
            }
        } finally {
            rendered.release();
        }
    }

    private void tintVertices(VertexFormat format, ByteBuffer vertices) {
        var elements = format.getElements();
        for (int i = 0; i < elements.size(); i++) {
            VertexFormatElement element = elements.get(i);
            if (element.getUsage() != VertexFormatElement.Usage.COLOR
                    || element.getType() != VertexFormatElement.Type.UBYTE || element.getCount() != 4) continue;
            float red = 1.0F - 0.25F * pulse;
            float green = 1.0F - 0.65F * pulse;
            float blue = 1.0F - 0.08F * pulse;
            for (int offset = format.getOffset(i); offset < vertices.limit(); offset += format.getVertexSize()) {
                tintChannel(vertices, offset, red);
                tintChannel(vertices, offset + 1, green);
                tintChannel(vertices, offset + 2, blue);
                tintChannel(vertices, offset + 3, alpha);
            }
        }
    }

    private static void tintChannel(ByteBuffer vertices, int offset, float factor) {
        vertices.put(offset, (byte) (Byte.toUnsignedInt(vertices.get(offset)) * factor));
    }

    /** Preserve forwarding for sources that wrap their own buffers, such as outline rendering. */
    private static void replayVertices(VertexConsumer target, VertexFormat format, ByteBuffer vertices) {
        var elements = format.getElements();
        for (int vertex = 0; vertex < vertices.limit(); vertex += format.getVertexSize()) {
            for (int i = 0; i < elements.size(); i++) {
                int offset = vertex + format.getOffset(i);
                switch (elements.get(i).getUsage()) {
                    case POSITION -> target.vertex(vertices.getFloat(offset), vertices.getFloat(offset + 4), vertices.getFloat(offset + 8));
                    case COLOR -> target.color(Byte.toUnsignedInt(vertices.get(offset)), Byte.toUnsignedInt(vertices.get(offset + 1)),
                            Byte.toUnsignedInt(vertices.get(offset + 2)), Byte.toUnsignedInt(vertices.get(offset + 3)));
                    case UV -> {
                        switch (elements.get(i).getIndex()) {
                            case 0 -> target.uv(vertices.getFloat(offset), vertices.getFloat(offset + 4));
                            case 1 -> target.overlayCoords(Short.toUnsignedInt(vertices.getShort(offset)), Short.toUnsignedInt(vertices.getShort(offset + 2)));
                            case 2 -> target.uv2(Short.toUnsignedInt(vertices.getShort(offset)), Short.toUnsignedInt(vertices.getShort(offset + 2)));
                        }
                    }
                    case NORMAL -> target.normal(vertices.get(offset) / 127.0F, vertices.get(offset + 1) / 127.0F, vertices.get(offset + 2) / 127.0F);
                    default -> { }
                }
            }
            target.endVertex();
        }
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
