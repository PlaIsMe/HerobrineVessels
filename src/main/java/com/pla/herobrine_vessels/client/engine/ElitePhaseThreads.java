package com.pla.herobrine_vessels.client.engine;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import net.minecraft.client.Minecraft;
import com.pla.herobrine_vessels.client.renderer.PhaseVfxShaders;
import com.pla.herobrine_vessels.client.renderer.WorldVfxPass;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.bus.api.SubscribeEvent;

/** Spatial black filaments and luminous white strands belonging to the physical transition. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class ElitePhaseThreads {
    private ElitePhaseThreads() {}
    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        var mc=Minecraft.getInstance(); if(mc.level==null) return;
        try (var pass = new WorldVfxPass(event)) {
        for(var entity:mc.level.entitiesForRendering()) if(entity instanceof HerobrineMob actor
                && (actor.isElitePhaseTransition() || actor.isRealmActivation()) && actor.isAlive() && actor.distanceToSqr(event.getCamera().getPosition())<80*80
                && event.getFrustum().isVisible(actor.getBoundingBox().inflate(5))) {
            boolean activation=actor.isRealmActivation();
            float t=((activation?actor.realmActivationElapsed():actor.elitePhaseElapsed())+event.getPartialTick().getGameTimeDeltaPartialTick(false))/20F;
            PoseStack pose=pass.pose; pose.pushPose();
            Vec3 base=actor.getPosition(event.getPartialTick().getGameTimeDeltaPartialTick(false)).subtract(event.getCamera().getPosition()).add(0,1.25,0);
            pose.translate(base.x,base.y,base.z);
            draw(pose,t,activation?3F:HerobrineMob.ELITE_PHASE_TOTAL_TICKS/20F,(actor.getUUID().getLeastSignificantBits()&65535)*.001,base.scale(-1));
            pose.popPose();
        }
        }
    }
    public static final int BLACK_STRANDS = 84;
    public static final int WHITE_STRANDS = 14;
    private static final int SEGMENTS = 72;
    private static float ease(float value) { float q=Mth.clamp(value,0,1);return q*q*(3-2*q); }
    /** The tip travels along the curve; the whole rope is never faded in at full length. */
    public static float extension(float time,float duration,boolean dark,int strand) {
        boolean activation=duration<5;
        float delay=(strand%7)*.065F;
        float grow=ease((time-delay)/(activation?.85F:dark?4.0F:5.2F));
        float retract=activation?.55F:HerobrineMob.ELITE_PHASE_RETRACT_TICKS/20F;
        return grow*(1-ease((time-(duration-retract))/retract));
    }
    private static void draw(PoseStack pose,float t,float duration,double seed,Vec3 eye) {
        if(t<=0 || t>=duration || PhaseVfxShaders.strands==null || PhaseVfxShaders.strandGlow==null)return;
        RenderSystem.enableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();
        try {
            for(int pass=0;pass<3;pass++) {
                boolean dark=pass==0;
                RenderSystem.setShader(() -> dark ? PhaseVfxShaders.strands : PhaseVfxShaders.strandGlow);
                RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                        dark ? GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA : GlStateManager.DestFactor.ONE,
                        GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
                int count=dark?BLACK_STRANDS:WHITE_STRANDS;
                for(int strand=0;strand<count;strand++) {
                    float length=extension(t,duration,dark,strand);if(length<.002F)continue;
                    Vec3[] points=new Vec3[SEGMENTS+1],sides=new Vec3[SEGMENTS+1];
                    for(int i=0;i<=SEGMENTS;i++)points[i]=point(length*i/SEGMENTS,strand,seed,t,dark);
                    for(int i=0;i<=SEGMENTS;i++) {
                        Vec3 tangent=points[Math.min(SEGMENTS,i+1)].subtract(points[Math.max(0,i-1)]).normalize();
                        Vec3 side=tangent.cross(eye.subtract(points[i])).normalize();
                        if(side.lengthSqr()<.01)side=tangent.cross(new Vec3(0,1,0)).normalize();
                        sides[i]=side;
                    }
                    for(int i=0;i<SEGMENTS;i++) {
                        float q=i/(float)SEGMENTS,v=(i+1F)/SEGMENTS;
                        float a=(1-ease((q-.75F)/.25F))*ease(length/.08F),z=(1-ease((v-.75F)/.25F))*ease(length/.08F);
                        if(pass==1) {
                            // A continuous soft additive halo, rather than opaque grey tube faces.
                            for(int band=0;band<6;band++) {
                                float x=band/3F-1,y=(band+1)/3F-1;
                                float ax=(float)Math.pow(1-x*x,2)*.19F,ay=(float)Math.pow(1-y*y,2)*.19F;
                                ribbon(b,pose,points[i],points[i+1],sides[i].scale(.075),sides[i+1].scale(.075),x,y,a*ax,a*ay,z*ax,z*ay,255);
                            }
                        }else {
                            double width=dark?.005:.010;
                            ribbon(b,pose,points[i],points[i+1],sides[i].scale(width),sides[i+1].scale(width),-1,1,a,a,z,z,dark?2:255);
                        }
                    }
                }
                var mesh = b.build();
                if (mesh != null) BufferUploader.drawWithShader(mesh);
            }
        } finally {
            RenderSystem.defaultBlendFunc();RenderSystem.disableBlend();RenderSystem.enableCull();RenderSystem.depthMask(true);
        }
    }
    // Torso-relative paths reconstructed from the reference: unequal crown curls, side whips
    // and trailing pairs. These are control points, not uniformly spaced radial directions.
    private static final double[][] WHITE_PATHS = {
        {-.1,.3, -.6,1.0, -1.5,1.8, -1.9,2.4, -1.8,3.5, -1.55,3.95},
        {-.2,.2, -.9,1.1, -1.6,1.8, -1.2,2.3, -.65,1.9, -1.0,1.55},
        {0,.4, -.25,1.3, -.65,2.3, -.45,3.2, .05,3.5, .45,2.85},
        {.1,.3, -.2,1.2, .25,2.1, .65,3.15, 1.05,3.3, .9,2.5},
        {.15,.35, .4,1.25, .45,2.4, 1.25,2.25, 2.35,2.1, 3.15,1.55},
        {.2,.25, .6,1.1, .25,1.85, .9,2.0, 1.55,2.6, 2.25,2.75},
        {-.2,.1, -.65,-.35, -1.1,-.85, -1.9,-1.3, -2.85,-1.65, -3.6,-1.95},
        {-.1,.2, -.75,-.25, -1.05,-.8, -1.8,-1.1, -2.8,-1.35, -3.3,-1.6},
        {-.2,.4, -.9,.55, -1.6,.75, -1.8,.2, -2.25,-.25, -2.85,-.2},
        {-.15,.1, -.5,-.4, -.9,-1.1, -.75,-1.65, -1.1,-2.05, -1.45,-1.8},
        {.2,.25, .9,-.15, 1.6,-.35, 2.45,-.75, 2.65,-1.5, 2.15,-2.05},
        {.15,.2, 1.05,-.1, 1.65,-.35, 2.65,-.55, 2.9,-1.25, 2.5,-1.55},
        {.2,.35, .8,.55, 1.35,.4, 2.05,.1, 2.55,.2, 2.95,-.15},
        {.1,.1, .6,-.45, 1.2,-.7, 1.7,-1.2, 1.65,-2.05, 1.25,-2.5}
    };
    private static Vec3 path(int strand,double u) {
        double[] data=WHITE_PATHS[strand];
        double at=Math.min(4.999999,u*5);
        int segment=(int)at; double q=at-segment;
        Vec3[] control=new Vec3[4];
        for(int i=0;i<4;i++) {
            int n=Math.max(0,Math.min(5,segment+i-1));
            control[i]=new Vec3(data[n*2],data[n*2+1],Math.sin(strand*1.7+n*.8)*.20*n/5);
        }
        Vec3 a=control[0],b=control[1],c=control[2],d=control[3];
        return b.scale(2).add(c.subtract(a).scale(q))
                .add(a.scale(2).subtract(b.scale(5)).add(c.scale(4)).subtract(d).scale(q*q))
                .add(a.scale(-1).add(b.scale(3)).subtract(c.scale(3)).add(d).scale(q*q*q)).scale(.5);
    }

    /** Continuous seeded motion: no frame-random vertices or simultaneous sine-wave spokes. */
    private static double noise(double time,double seed) {
        double tick=Math.floor(time),q=time-tick;
        q=q*q*q*(q*(q*6-15)+10);
        double a=Math.sin(tick*127.1+seed*311.7)*43758.5453;
        double b=Math.sin((tick+1)*127.1+seed*311.7)*43758.5453;
        return ((a-Math.floor(a))*(1-q)+(b-Math.floor(b))*q)*2-1;
    }
    private static Vec3 point(double u,int strand,double seed,float time,boolean dark) {
        if(dark) {
            double phase=strand*2.399963+seed*.11;
            double reach=1.8+.8*(.5+.5*Math.sin(phase*3.1));
            Vec3 direction=new Vec3(Math.cos(phase),Math.sin(phase)*1.12,Math.sin(phase*2.7)*.60).normalize();
            Vec3 side=new Vec3(-Math.sin(phase),Math.cos(phase),Math.cos(phase*1.7)*.25).normalize();
            double wave=Math.sin(u*11-time*.8+phase)*Math.sin(u*Math.PI)*.42;
            wave+=noise(time*.5+u*2,phase)*u*.28;
            return new Vec3(Math.cos(phase)*.15,Math.sin(phase*1.7)*.38,Math.sin(phase)*.12)
                    .add(direction.scale(reach*u)).add(side.scale(wave))
                    .add(0,0,Math.sin(u*9+phase-time*.6)*Math.sin(u*Math.PI)*.32);
        }
        Vec3 curve=path(strand,u),neighbour=path(strand^1,u);
        double key=seed*.17+(strand/2)*9.13;
        double pinch=.50+noise(time*.27,key+6)*.24;
        double contact=(1-ease((float)((Math.abs(u-pinch)-.035)/.18)))
                *(1-ease((float)((curve.distanceTo(neighbour)-.45)/.7)));
        contact*=ease((float)(noise(time*.4,key+9)*.8+.65));
        // Both members approach their shared midpoint; contact travels without popping.
        curve=curve.lerp(neighbour,contact*.49);
        double independent=(1-contact)*(strand%2==0?1:-1);
        double envelope=Math.sin(u*Math.PI*.7)*u;
        double dx=noise(time*.47+u*1.6,key+2)*.55;
        double dy=noise(time*.39+u*1.9,key+4)*.55;
        double dz=noise(time*.33+u*2.1,key+8)*.50;
        dx+=independent*noise(time*.72+u*2.4,key+12)*.40;
        dy+=independent*noise(time*.61+u*2.0,key+14)*.35;
        return curve.add(dx*envelope,dy*envelope,dz*envelope);

    }
    private static void ribbon(BufferBuilder b,PoseStack pose,Vec3 a,Vec3 z,Vec3 sa,Vec3 sz,
                               float x,float y,float ax,float ay,float zx,float zy,int color) {
        vertex(b,pose,a.add(sa.scale(x)),color,ax);vertex(b,pose,z.add(sz.scale(x)),color,zx);
        vertex(b,pose,z.add(sz.scale(y)),color,zy);vertex(b,pose,a.add(sa.scale(y)),color,ay);
    }
    private static void vertex(BufferBuilder b,PoseStack pose,Vec3 point,int color,float alpha) {
        b.addVertex(pose.last().pose(),(float)point.x,(float)point.y,(float)point.z).setColor(color,color,color,(int)(Mth.clamp(alpha,0,1)*255));
    }
}
