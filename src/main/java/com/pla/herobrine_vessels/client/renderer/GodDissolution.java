package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/** Full-bright skin fragments during the death burst. */
final class GodDissolution implements VertexConsumer {
    private final VertexConsumer out;
    private final float progress;
    private final int glowR, glowG, glowB;
    private final Vertex[] quad={new Vertex(),new Vertex(),new Vertex(),new Vertex()};
    private int index;
    private int defaultR=255,defaultG=255,defaultB=255,defaultA=255;
    private static final class Vertex {
        double x,y,z; float u,v,nx,ny,nz; int r=255,g=255,b=255,a=255,ou,ov,lu,lv;
    }
    GodDissolution(VertexConsumer out, float progress) { this(out, progress, 255, 20, 45); }
    GodDissolution(VertexConsumer out, float progress, int red, int green, int blue) {
        this.out=out; this.progress=progress; glowR=red; glowG=green; glowB=blue;
    }
    private Vertex current() { return quad[index]; }
    @Override public VertexConsumer vertex(double x,double y,double z) { var v=current();v.x=x;v.y=y;v.z=z;return this; }
    @Override public VertexConsumer color(int r,int g,int b,int a) { var v=current();v.r=r;v.g=g;v.b=b;v.a=a;return this; }
    @Override public VertexConsumer uv(float u,float v) { current().u=u;current().v=v;return this; }
    @Override public VertexConsumer overlayCoords(int u,int v) { current().ou=u;current().ov=v;return this; }
    @Override public VertexConsumer uv2(int u,int v) { current().lu=u;current().lv=v;return this; }
    @Override public VertexConsumer normal(float x,float y,float z) { var v=current();v.nx=x;v.ny=y;v.nz=z;return this; }
    @Override public void defaultColor(int r,int g,int b,int a) { defaultR=r;defaultG=g;defaultB=b;defaultA=a; }
    @Override public void unsetDefaultColor() { defaultR=defaultG=defaultB=defaultA=255; }
    @Override public void endVertex() {
        if(++index<4) return;
        index=0;
        float u=0,v=0; for(Vertex point:quad) {u+=point.u;v+=point.v;}
        int hash=(Math.round(u*4096)*73428767 ^ Math.round(v*4096)*912931) & 0x7fffffff;
        float threshold=(hash%997)/997F;
        float dissolve=Mth.clamp((progress-.2F)/.8F,0,1);
        if(threshold<dissolve) return;
        double spread=Math.max(0,progress-.25F)*.8;
        double dx=((hash%17)-8)*spread/8,dy=spread*(.5+(hash%7)*.18),dz=(((hash/17)%17)-8)*spread/8;
        for(Vertex point:quad) {
            float glow=Mth.clamp((progress-.3F)*1.1F,0,.7F);
            out.vertex(point.x+dx,point.y+dy,point.z+dz)
                    .color((int)Mth.lerp(glow,point.r,glowR),(int)Mth.lerp(glow,point.g,glowG),(int)Mth.lerp(glow,point.b,glowB),point.a)
                    .uv(point.u,point.v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240,240).normal(point.nx,point.ny,point.nz).endVertex();
            point.r=defaultR;point.g=defaultG;point.b=defaultB;point.a=defaultA;
        }
    }
}
