package com.pla.herobrine_vessels.client.engine;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.pla.herobrine_vessels.mixin.client.TransformationCompositeStateAccessor;
import com.pla.herobrine_vessels.mixin.client.TransformationRenderTypeAccessor;
import com.pla.herobrine_vessels.mixin.client.TransformationTextureStateAccessor;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Local to the two transformation draws; ordinary NPC rendering never passes through this buffer. */
final class TransformationBufferSource implements MultiBufferSource {
    private final MultiBufferSource delegate;
    private final float alpha;
    private final float pulse;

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
        return new FadeVertexConsumer(delegate.getBuffer(type), alpha, pulse);
    }

    private record FadeVertexConsumer(VertexConsumer delegate, float alpha, float pulse) implements VertexConsumer {
        @Override public VertexConsumer vertex(double x, double y, double z) { delegate.vertex(x, y, z); return this; }
        @Override public VertexConsumer color(int red, int green, int blue, int opacity) {
            delegate.color((int) (red * (1.0F - 0.25F * pulse)), (int) (green * (1.0F - 0.65F * pulse)),
                    (int) (blue * (1.0F - 0.08F * pulse)), (int) (opacity * alpha));
            return this;
        }
        @Override public VertexConsumer uv(float u, float v) { delegate.uv(u, v); return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { delegate.overlayCoords(u, v); return this; }
        @Override public VertexConsumer uv2(int u, int v) { delegate.uv2(u, v); return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { delegate.normal(x, y, z); return this; }
        @Override public void endVertex() { delegate.endVertex(); }
        @Override public void defaultColor(int red, int green, int blue, int opacity) {
            delegate.defaultColor((int) (red * (1.0F - 0.25F * pulse)), (int) (green * (1.0F - 0.65F * pulse)),
                    (int) (blue * (1.0F - 0.08F * pulse)), (int) (opacity * alpha));
        }
        @Override public void unsetDefaultColor() { delegate.unsetDefaultColor(); }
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
