package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Head-attached white flare, shared by the physical elite and its cinematic proxy. */
public final class EliteEyeFlare extends RenderType {
    private static final RenderType LIGHT = create("elite_eye_flare", DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS, 4096, false, true, CompositeState.builder()
                    .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                    .setTextureState(new TextureStateShard(ResourceLocation.fromNamespaceAndPath("annoyinglib", "textures/misc/solid_white.png"),false,false))
                    .setTransparencyState(ADDITIVE_TRANSPARENCY).setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    private EliteEyeFlare(String n,VertexFormat f,VertexFormat.Mode m,int s,boolean c,boolean sorted,Runnable setup,Runnable clear) {
        super(n,f,m,s,c,sorted,setup,clear);
    }
    private static float smooth(float value) {
        float t=Mth.clamp(value,0,1); return t*t*(3-2*t);
    }
    /** Reference's finite pulse: pinpoint, expanding eye bloom, brief peak, then normal eyes. */
    public static float strength(float seconds) {
        return smooth((seconds-12.615F)/.08F)*(1-smooth((seconds-12.93F)/.12F));
    }
    public static void draw(PoseStack pose, MultiBufferSource buffers,float seconds) {
        float glow=strength(seconds); if(glow<=0) return;
        float spread=smooth((seconds-12.625F)/.14F);
        float bloom=smooth((seconds-12.65F)/.15F);
        VertexConsumer v=buffers.getBuffer(LIGHT);
        for(float eye:new float[]{-2,2}) {
            // A tiny lower-central seed expands across the rectangular eye before the broad bloom.
            float cx=eye+(eye<0?.12F:-.12F), cy=-3.38F;
            float core=.04F+spread*spread*2.35F;
            disc(v,pose,cx,cy,core,glow,1.0F);
            disc(v,pose,eye,-3.5F,.10F+bloom*4.8F,.70F*glow*bloom,2.4F);
            disc(v,pose,eye,-3.5F,.15F+bloom*7.0F,.14F*glow*bloom,2.0F);
            for(int i=0;i<8;i++) {
                double angle=i*Math.PI/4+.12;
                float dx=(float)Math.cos(angle),dy=(float)Math.sin(angle);
                float length=(i%2==0?5.6F:3.2F)*spread*(.92F+.08F*(float)Math.sin(i*2.7));
                for(int along=0;along<20;along++) for(int across=0;across<8;across++) {
                    for(float[] q:new float[][]{{along/20F,across/4F-1},{(along+1)/20F,across/4F-1},
                            {(along+1)/20F,(across+1)/4F-1},{along/20F,(across+1)/4F-1}}) {
                        float width=(.07F+.44F*spread)*(1-q[0])+.015F;
                        float alpha=glow*spread*(float)Math.pow(1-q[0],2.3)*(1-q[1]*q[1])*(1-q[1]*q[1]);
                        point(v,pose,cx+dx*q[0]*length-dy*q[1]*width,
                                cy+dy*q[0]*length+dx*q[1]*width,alpha);
                    }
                }
            }
        }
    }
    private static void disc(VertexConsumer v,PoseStack pose,float x,float y,float radius,float opacity,float falloff) {
        for(int band=0;band<28;band++) {
            float a=band/28F,b=(band+1)/28F;
            float inner=opacity*(float)Math.pow(1-a*a,falloff);
            float outer=opacity*(float)Math.pow(1-b*b,falloff);
            for(int i=0;i<40;i++) {
                double u=i*Math.PI*2/40,w=(i+1)*Math.PI*2/40;
                point(v,pose,x+(float)Math.cos(u)*a*radius,y+(float)Math.sin(u)*a*radius,inner);
                point(v,pose,x+(float)Math.cos(w)*a*radius,y+(float)Math.sin(w)*a*radius,inner);
                point(v,pose,x+(float)Math.cos(w)*b*radius,y+(float)Math.sin(w)*b*radius,outer);
                point(v,pose,x+(float)Math.cos(u)*b*radius,y+(float)Math.sin(u)*b*radius,outer);
            }
        }
    }
    private static void point(VertexConsumer v,PoseStack pose,float x,float y,float a) {
        // The optical halo sits just in front of the outer hood (4.5 pixels), so the hood
        // cannot clip its bloom. ONE/ONE additive blending needs premultiplied RGB falloff.
        v.vertex(pose.last().pose(),x/16,y/16,-4.56F/16).color(a,a,a,a).uv(.5F,.5F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(pose.last().normal(),0,0,-1).endVertex();
    }
}
