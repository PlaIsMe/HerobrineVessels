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
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Texture-aware translucent reflection pass; never alters ordinary entity rendering. */
final class RealmReflectionBuffer implements MultiBufferSource {
    private final MultiBufferSource delegate;
    private final float alpha;
    private final Vector3f floorNormal;
    private final float floorDistance;

    RealmReflectionBuffer(MultiBufferSource delegate, float alpha, Matrix4f view, float floorY) {
        this.delegate = delegate;
        this.alpha = Mth.clamp(alpha, 0.0F, 1.0F);
        this.floorNormal = view.transformDirection(new Vector3f(0, 1, 0)).normalize();
        this.floorDistance = floorNormal.dot(view.transformPosition(new Vector3f(0, floorY, 0)));
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        if (type.format() == DefaultVertexFormat.NEW_ENTITY && type instanceof TransformationRenderTypeAccessor accessor) {
            RenderStateShard.EmptyTextureStateShard state = ((TransformationCompositeStateAccessor) (Object) accessor.herobrineVessels$state()).herobrineVessels$textureState();
            Optional<ResourceLocation> texture = ((TransformationTextureStateAccessor) state).herobrineVessels$texture();
            if (texture.isPresent()) type = BlendRenderType.forTexture(texture.get());
        }
        return new FadeVertexConsumer(delegate.getBuffer(type), alpha, floorNormal, floorDistance);
    }

    private record FadeVertexConsumer(VertexConsumer delegate, float alpha, Vector3f normal, float distance) implements VertexConsumer {
        @Override public VertexConsumer vertex(double x, double y, double z) {
            // Intersect the view ray through each mirrored vertex with the floor.
            // Its screen position is preserved, but depth now lies above the opaque floor.
            double denominator = normal.x * x + normal.y * y + normal.z * z;
            double scale = denominator < -0.0001 ? distance / denominator : 0;
            delegate.vertex(x * scale, y * scale, z * scale);
            return this;
        }
        @Override public VertexConsumer color(int red, int green, int blue, int opacity) {
            delegate.color(red, green, blue, (int) (opacity * alpha));
            return this;
        }
        @Override public VertexConsumer uv(float u, float v) { delegate.uv(u, v); return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { delegate.overlayCoords(u, v); return this; }
        @Override public VertexConsumer uv2(int u, int v) { delegate.uv2(u, v); return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { delegate.normal(x, y, z); return this; }
        @Override public void endVertex() { delegate.endVertex(); }
        @Override public void defaultColor(int red, int green, int blue, int opacity) {
            delegate.defaultColor(red, green, blue, (int) (opacity * alpha));
        }
        @Override public void unsetDefaultColor() { delegate.unsetDefaultColor(); }
    }

    private static final class BlendRenderType extends RenderType {
        private static final Map<ResourceLocation, RenderType> CACHE = new HashMap<>();

        private BlendRenderType() {
            super("vessels_reflection_unused", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256,
                    false, true, () -> {}, () -> {});
        }

        private static RenderType forTexture(ResourceLocation texture) {
            // No depth writes: both models can blend at coincident surfaces without one hiding the other.
            return CACHE.computeIfAbsent(texture, location -> create("vessels_reflection", DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS, 256, false, true, CompositeState.builder()
                            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                            .setTextureState(new TextureStateShard(location, false, false))
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY)
                            .setWriteMaskState(COLOR_WRITE).createCompositeState(false)));
        }
    }
}
