package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Layer the author's original texture with additive light; no replacement bitmap or particle cloud. */
public final class PortalGlow extends RenderType {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "textures/entities/portal.png");
    public static final RenderType LIGHT = create("vessels_portal_glow", DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS, 256, false, true, CompositeState.builder()
                    .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                    .setTextureState(new TextureStateShard(TEXTURE, false, false))
                    .setTransparencyState(ADDITIVE_TRANSPARENCY).setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP).setOverlayState(OVERLAY)
                    .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).createCompositeState(false));

    private PortalGlow(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling,
                       boolean sorted, Runnable setup, Runnable clear) { super(name,format,mode,size,crumbling,sorted,setup,clear); }

    /** Draw in local XY, centered at the origin. Caller supplies orientation and growth. */
    public static void draw(PoseStack pose, MultiBufferSource buffers, float radius, float time, float alpha) {
        layer(pose,buffers,radius*1.15F,time*5,1,.18F,.015F,alpha*.32F,-.012F);
        layer(pose,buffers,radius*1.04F,-time*7,1,.42F,.035F,alpha*.65F,-.006F);
        layer(pose,buffers,radius,time*9,1,.85F,.48F,alpha,0);
        layer(pose,buffers,radius*.85F,-time*4,1,1,.85F,alpha*.75F,.006F);
    }

    private static void layer(PoseStack pose, MultiBufferSource buffers, float radius, float rotation,
                              float r,float g,float b,float alpha,float depth) {
        pose.pushPose(); pose.translate(0,0,depth); pose.mulPose(Axis.ZP.rotationDegrees(rotation));
        VertexConsumer out=buffers.getBuffer(LIGHT);
        vertex(out,pose,-radius,-radius,0,1,r,g,b,alpha);
        vertex(out,pose,radius,-radius,1,1,r,g,b,alpha);
        vertex(out,pose,radius,radius,1,0,r,g,b,alpha);
        vertex(out,pose,-radius,radius,0,0,r,g,b,alpha);
        pose.popPose();
    }
    private static void vertex(VertexConsumer out,PoseStack pose,float x,float y,float u,float v,float r,float g,float b,float alpha) {
        out.vertex(pose.last().pose(),x,y,0).color(r,g,b,alpha).uv(u,v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(pose.last().normal(),0,0,1).endVertex();
    }
}
