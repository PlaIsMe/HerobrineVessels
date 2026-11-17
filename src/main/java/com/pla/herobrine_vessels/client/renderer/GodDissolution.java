package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import java.util.Random;

/** Bounded, deterministic fragments and full-bright rays; no destructive lightning entities. */
final class GodDissolution implements VertexConsumer {
    private final VertexConsumer out;
    private final float progress;
    private final Vertex[] quad={new Vertex(),new Vertex(),new Vertex(),new Vertex()};
    private int index;
    private int defaultR=255,defaultG=255,defaultB=255,defaultA=255;
    private static final class Vertex {
        double x,y,z; float u,v,nx,ny,nz; int r=255,g=255,b=255,a=255,ou,ov,lu,lv;
    }
    GodDissolution(VertexConsumer out, float progress) { this.out=out; this.progress=progress; }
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
                    .color((int)Mth.lerp(glow,point.r,255),(int)Mth.lerp(glow,point.g,210),(int)Mth.lerp(glow,point.b,255),point.a)
                    .uv(point.u,point.v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240,240).normal(point.nx,point.ny,point.nz).endVertex();
            point.r=defaultR;point.g=defaultG;point.b=defaultB;point.a=defaultA;
        }
    }
    static void rays(PoseStack pose, MultiBufferSource buffers, float progress, float age) {
        if(progress<=.1F || progress>=1) return;
        VertexConsumer out=buffers.getBuffer(RenderType.lightning());
        Random random=new Random(432);
        float strength=Mth.sin(progress*(float)Math.PI);
        pose.pushPose(); pose.translate(0,1,0);
        for(int i=0;i<16;i++) {
            pose.pushPose();
            pose.mulPose(Axis.XP.rotationDegrees(random.nextFloat()*360+age*.6F));
            pose.mulPose(Axis.YP.rotationDegrees(random.nextFloat()*360+age*.8F));
            pose.mulPose(Axis.ZP.rotationDegrees(random.nextFloat()*360));
            float length=(1+random.nextFloat()*4)*strength, width=.05F+.18F*strength;
            out.vertex(pose.last().pose(),0,0,0).color(255,245,255,(int)(220*strength)).endVertex();
            out.vertex(pose.last().pose(),-width,length,0).color(190,60,255,0).endVertex();
            out.vertex(pose.last().pose(),width,length,0).color(255,80,110,0).endVertex();
            out.vertex(pose.last().pose(),0,0,0).color(255,245,255,(int)(220*strength)).endVertex();
            pose.popPose();
        }
        pose.popPose();
    }
}
