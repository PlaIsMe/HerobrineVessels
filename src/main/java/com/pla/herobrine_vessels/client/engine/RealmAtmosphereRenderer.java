package com.pla.herobrine_vessels.client.engine;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.world.RealmAtmosphere;
import com.pla.herobrine_vessels.world.VesselsRealm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;

/** World-anchored flame shells and distant, camera-centred red-black sky formations. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class RealmAtmosphereRenderer {
    private static ShaderInstance fireShader;
    private static ShaderInstance fireGlowShader;
    private static ShaderInstance skyShader;
    private static final ResourceLocation FIRE_TEXTURE = id("textures/vfx/realm_flame.png");
    private static final float[][] FORMATIONS = formations();
    private RealmAtmosphereRenderer() {}

    @SubscribeEvent public static void shaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("realm_fire"),
                DefaultVertexFormat.POSITION_TEX), shader -> fireShader = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("realm_fire_glow"),
                DefaultVertexFormat.POSITION_TEX), shader -> fireGlowShader = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("realm_formations"),
                DefaultVertexFormat.POSITION_COLOR_TEX), shader -> skyShader = shader);
    }

    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, path); }
    private static float time(float partial) {
        var mc = Minecraft.getInstance();
        return (float)((mc.level.getGameTime() + (mc.isPaused() ? mc.getFrameTime() : partial)) / 20.0);
    }

    public static void sky(PoseStack pose, float partial) {
        if (skyShader == null) return;
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(() -> skyShader);
        skyShader.safeGetUniform("SceneTime").set(time(partial));
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR_TEX);
        // Raw local sky coordinates retain a stationary three-dimensional material in the shader.
        pose.pushPose();
        RenderSystem.getModelViewStack().pushPose();
        try {
            RenderSystem.getModelViewStack().mulPoseMatrix(pose.last().pose());
            RenderSystem.applyModelViewMatrix();
            for (float[] vertex : FORMATIONS)
                b.vertex(vertex[0], vertex[1], vertex[2]).color(255,255,255,255).uv(0,0).endVertex();
            BufferUploader.drawWithShader(b.end());
        } finally {
            RenderSystem.getModelViewStack().popPose();
            RenderSystem.applyModelViewMatrix();
            pose.popPose();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
        }
    }

    /** One-block footprint with a stable, position-seeded height from 1.5 to 2 blocks. */
    public static float fireHeight(BlockPos site) {
        return 1.5F + (RealmAtmosphere.hash(site.getX()>>4,site.getZ()>>4) >>> 40 & 65535)/65535F*.5F;
    }

    /** World-aligned flame meshes and soft emission, never a camera-facing sheet. */
    public static void fire(RenderLevelStageEvent event) {
        if (fireShader == null || fireGlowShader == null) return;
        var mc = Minecraft.getInstance();
        Vec3 camera = event.getCamera().getPosition();
        int radius = Math.min(10, mc.options.getEffectiveRenderDistance());
        int cx = Mth.floor(camera.x) >> 4, cz = Mth.floor(camera.z) >> 4;
        var sites = new ArrayList<BlockPos>();
        for (int x = cx-radius; x <= cx+radius; x++) for (int z = cz-radius; z <= cz+radius; z++) {
            if (!mc.level.hasChunk(x,z)) continue;
            BlockPos p = RealmAtmosphere.fireSite(x,z);
            if (p != null && mc.level.getBlockState(p).is(HerobrineVesselsModBlocks.REALM_FIRE.get())
                    && event.getFrustum().isVisible(new AABB(p.getX()-.12, p.getY()-fireHeight(p)*1.06, p.getZ()-.12,
                    p.getX()+1.12, p.getY()+fireHeight(p)*1.06, p.getZ()+1.12))) sites.add(p);
        }
        sites.sort(Comparator.comparingDouble((BlockPos p) -> p.distToCenterSqr(camera.x,camera.y,camera.z)).reversed());
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        mc.getTextureManager().getTexture(FIRE_TEXTURE).setFilter(true, false);
        RenderSystem.setShaderTexture(0, FIRE_TEXTURE);
        RenderSystem.setShader(() -> fireShader);
        fireShader.safeGetUniform("SceneTime").set(time(event.getPartialTick()));
        fireShader.safeGetUniform("ViewRotation").set(event.getPoseStack().last().pose());
        fireGlowShader.safeGetUniform("SceneTime").set(time(event.getPartialTick()));
        fireGlowShader.safeGetUniform("ViewRotation").set(event.getPoseStack().last().pose());
        try {
            for (BlockPos p : sites) {
                double dx=p.getX()-camera.x, dy=p.getY()-camera.y, dz=p.getZ()-camera.z;
                float distance=(float)Math.sqrt((dx+.5)*(dx+.5)+(dz+.5)*(dz+.5));
                float fade=Mth.clamp((radius*16F-distance)/20F,0,1);
                if (fade <= 0) continue;
                float phase=(RealmAtmosphere.hash(p.getX()>>4,p.getZ()>>4) >>> 24 & 255)/255F*71F;
                for (ShaderInstance shader : new ShaderInstance[]{fireShader,fireGlowShader}) {
                    shader.safeGetUniform("FireOrigin").set((float)dx,(float)dy,(float)dz);
                    shader.safeGetUniform("FirePhase").set(phase);
                    shader.safeGetUniform("FireHeight").set(fireHeight(p));
                    shader.safeGetUniform("ViewFade").set(fade);
                }
                // Underneath first: from overhead the real volume must cover its own reflection.
                if (camera.y > VesselsRealm.FLOOR_Y+.025) {
                    drawFlame(fireShader,1F);
                    drawFlame(fireGlowShader,1F);
                }
                drawFlame(fireShader,0F);
                // End in additive mode so later level rendering never inherits MAX blending.
                drawFlame(fireGlowShader,0F);
            }
        } finally {
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
        }
    }

    private static void drawFlame(ShaderInstance shader,float mirror) {
        shader.safeGetUniform("Mirror").set(mirror);
        RenderSystem.setShader(() -> shader);
        BufferBuilder b=Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        // Three broad, tapered, curved lobes have real horizontal cross-sections and closed tips.
        // Their irregular centres avoid a box rim or crossed-sheet outline from overhead.
        for (int lobe=0;lobe<3;lobe++) for(int row=0;row<7;row++) for(int side=0;side<8;side++) {
            float y=row/7F, next=(row+1)/7F;
            flameVertex(b,lobe,side,y,side); flameVertex(b,lobe,side+1,y,side);
            flameVertex(b,lobe,side+1,next,side); flameVertex(b,lobe,side,next,side);
        }
        BufferUploader.drawWithShader(b.end());
    }

    private static void flameVertex(BufferBuilder b,int lobe,int side,float y,int segment) {
        float offset=lobe*Mth.TWO_PI/3;
        float centre=.12F;
        float radius=.35F*(float)Math.pow(1-y,.65)*(.96F+.04F*Mth.cos(y*9+lobe));
        float angle=side*Mth.TWO_PI/8+.22F*Mth.sin(y*5+lobe);
        float curl=y*y*.075F;
        float x=.5F+centre*Mth.cos(offset)+curl*Mth.sin(y*5+lobe)+radius*Mth.cos(angle);
        float z=.5F+centre*Mth.sin(offset)+curl*Mth.cos(y*4+lobe)+radius*Mth.sin(angle);
        float height=.86F+.07F*lobe;
        int half=segment/4;
        float u=(side-half*4)/4F;
        b.vertex(x,y*height,z).uv(u+(lobe*2+half)*2,1-y).endVertex();
    }

    private static float[][] formations() {
        Random random = new Random(0x7E551E5);
        var vertices = new ArrayList<float[]>();
        int rings=18, sides=20;
        for (int i=0;i<17;i++) {
            double angle=i*Math.PI*2/17 + random.nextDouble()*.15;
            float distance=74+random.nextFloat()*20;
            float centerY=12+random.nextFloat()*30, height=32+random.nextFloat()*58;
            float width=9+random.nextFloat()*13, direction=i%3==0?1:-1;
            float[][][] points=new float[rings+1][sides][];
            for(int r=0;r<=rings;r++) {
                float t=r/(float)rings;
                float taper=(float)Math.pow(Math.sin(t*Math.PI/2),.72) * (1-.35F*t*t);
                taper *= .85F+.17F*(float)Math.sin(t*13+i*2)+.12F*(float)Math.sin(t*23+i);
                for(int s=0;s<sides;s++) {
                    double a=s*Math.PI*2/sides;
                    float rough=.78F+random.nextFloat()*.44F;
                    float radius=width*taper*rough;
                    points[r][s]=new float[]{(float)Math.cos(angle)*distance+(float)Math.cos(a)*radius+4*(float)Math.sin(t*5+i),
                            centerY+direction*(t-.5F)*height+(r==0?0:(random.nextFloat()-.5F)*3),
                            (float)Math.sin(angle)*distance+(float)Math.sin(a)*radius};
                }
            }
            for(int r=0;r<rings;r++) for(int s=0;s<sides;s++) {
                int next=(s+1)%sides;
                vertices.add(points[r][s]); vertices.add(points[r+1][s]); vertices.add(points[r+1][next]);
                vertices.add(points[r][s]); vertices.add(points[r+1][next]); vertices.add(points[r][next]);
            }
            float[] cap={(float)Math.cos(angle)*distance+4*(float)Math.sin(5+i),centerY+direction*.5F*height,(float)Math.sin(angle)*distance};
            for(int s=0;s<sides;s++) { vertices.add(points[rings][s]); vertices.add(cap); vertices.add(points[rings][(s+1)%sides]); }
        }
        return vertices.toArray(float[][]::new);
    }
}

