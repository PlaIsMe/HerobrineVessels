package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;

/** Soft additive light in the same depth-preserving post-world pass as PortalGlow. */
public final class WardenGlow extends RenderType {
    public static final RenderType LIGHT = create("warden_consumption_light", DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS, 262144, false, false, CompositeState.builder()
                    .setShaderState(new ShaderStateShard(() -> PhaseVfxShaders.warden))
                    .setTransparencyState(PhaseVfxShaders.PREMULTIPLIED_ADDITIVE).setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).createCompositeState(false));

    private WardenGlow(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling,
                       boolean sorted, Runnable setup, Runnable clear) { super(name,format,mode,size,crumbling,sorted,setup,clear); }

    public static void sprite(VertexConsumer out, PoseStack pose, float width, float height,
                              float r, float g, float b, float strength) {
        vertex(out,pose,-width,-height,0,0,r,g,b,strength);
        vertex(out,pose,width,-height,1,0,r,g,b,strength);
        vertex(out,pose,width,height,1,1,r,g,b,strength);
        vertex(out,pose,-width,height,0,1,r,g,b,strength);
    }
    private static void vertex(VertexConsumer out,PoseStack pose,float x,float y,float u,float v,float r,float g,float b,float a) {
        out.addVertex(pose.last().pose(),x,y,0).setColor(r,g,b,a).setUv(u,v);
    }
}
