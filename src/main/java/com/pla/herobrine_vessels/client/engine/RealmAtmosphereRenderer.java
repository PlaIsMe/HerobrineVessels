package com.pla.herobrine_vessels.client.engine;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexSorting;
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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;

/** Reference-driven curved flame meshes and distant, camera-centred red-black sky formations. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class RealmAtmosphereRenderer {
    private static ShaderInstance fireShader;
    private static ShaderInstance fireGlowShader;
    private static ShaderInstance skyShader;
    private static final ResourceLocation FIRE_TEXTURE = id("textures/vfx/realm_flame.png");
    private static VertexBuffer formationMesh;
    private RealmAtmosphereRenderer() {}

    @SubscribeEvent public static void shaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("realm_fire"),
                DefaultVertexFormat.POSITION_TEX), shader -> fireShader = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("realm_fire_glow"),
                DefaultVertexFormat.POSITION_TEX), shader -> fireGlowShader = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("realm_formations"),
                DefaultVertexFormat.POSITION_TEX_COLOR), shader -> skyShader = shader);
    }

    @SubscribeEvent public static void preloadRealmTextures(RegisterClientReloadListenersEvent event) {
        // Decode/upload the large reference atlas under the resource-loading screen, not on
        // the first cinematic crossfade. TextureManager retains ownership and reload behavior.
        event.registerReloadListener((ResourceManagerReloadListener) resources -> {
            var textures = Minecraft.getInstance().getTextureManager();
            textures.getTexture(FIRE_TEXTURE);
            textures.getTexture(id("textures/environment/vessels_sky.png"));
            textures.getTexture(id("textures/entities/portal.png"));
            textures.getTexture(id("textures/particle/vessel_light.png"));
        });
    }

    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, path); }
    private static float time(float partial) {
        var mc = Minecraft.getInstance();
        return (float)((mc.level.getGameTime() + (mc.isPaused() ? mc.getTimer().getGameTimeDeltaPartialTick(false) : partial)) / 20.0);
    }

    public static void sky(PoseStack pose, float partial) {
        if (skyShader == null) return;
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(() -> skyShader);
        skyShader.safeGetUniform("SceneTime").set(time(partial));
        try {
            if (formationMesh == null) {
                formationMesh = new VertexBuffer(VertexBuffer.Usage.STATIC);
                BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
                // Local sky coordinates keep the material fixed while the vertex shader animates the shape.
                for (float[] vertex : formations()) {
                    builder.addVertex(vertex[0], vertex[1], vertex[2]).setUv(0, 0).setColor(255, 255, 255, 255);
                }
                formationMesh.bind();
                formationMesh.upload(builder.buildOrThrow());
            } else {
                formationMesh.bind();
            }
            var view = new org.joml.Matrix4f(RenderSystem.getModelViewStack()).mul(pose.last().pose());
            formationMesh.drawWithShader(view, RenderSystem.getProjectionMatrix(), skyShader);
        } finally {
            VertexBuffer.unbind();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
        }
    }

    /** One-block footprint with a stable, position-seeded height from 1.5 to 2 blocks. */
    public static float fireHeight(BlockPos site) {
        return 1.5F + (RealmAtmosphere.hash(site.getX()>>4,site.getZ()>>4) >>> 40 & 65535)/65535F*.5F;
    }

    /** World-aligned flame meshes and soft emission, never a camera-facing sheet. */
    public static void fire(RenderLevelStageEvent event, PoseStack pose) {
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
        renderSites(pose, camera, sites, time(event.getPartialTick().getGameTimeDeltaPartialTick(false)), radius * 16F);
    }

    /** Shared native fire geometry for a local realm stage; no world chunk access. */
    public static void renderSites(PoseStack pose, Vec3 camera, java.util.List<BlockPos> positions, float sceneTime, float range) {
        if (fireShader == null || fireGlowShader == null) return;
        var mc = Minecraft.getInstance();
        var sites = new ArrayList<>(positions);
        sites.sort(Comparator.comparingDouble((BlockPos p) -> p.distToCenterSqr(camera.x,camera.y,camera.z)).reversed());
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        mc.getTextureManager().getTexture(FIRE_TEXTURE).setFilter(true, false);
        RenderSystem.setShaderTexture(0, FIRE_TEXTURE);
        RenderSystem.setShader(() -> fireShader);
        fireShader.safeGetUniform("SceneTime").set(sceneTime);
        fireShader.safeGetUniform("ViewRotation").set(pose.last().pose());
        fireGlowShader.safeGetUniform("SceneTime").set(sceneTime);
        fireGlowShader.safeGetUniform("ViewRotation").set(pose.last().pose());
        try {
            for (BlockPos p : sites) {
                double dx=p.getX()-camera.x, dy=p.getY()-camera.y, dz=p.getZ()-camera.z;
                float distance=(float)Math.sqrt((dx+.5)*(dx+.5)+(dz+.5)*(dz+.5));
                float fade=Mth.clamp((range-distance)/20F,0,1);
                if (fade <= 0) continue;
                float phase=(RealmAtmosphere.hash(p.getX()>>4,p.getZ()>>4) >>> 24 & 255)/255F*71F;
                for (ShaderInstance shader : new ShaderInstance[]{fireShader,fireGlowShader}) {
                    shader.safeGetUniform("FireOrigin").set((float)dx,(float)dy,(float)dz);
                    shader.safeGetUniform("FirePhase").set(phase);
                    shader.safeGetUniform("FireHeight").set(fireHeight(p));
                    shader.safeGetUniform("ViewFade").set(fade);
                }
                // Underneath first: from overhead the real flame must cover its own reflection.
                if (camera.y > VesselsRealm.FLOOR_Y+.025) {
                    var order=VertexSorting.byDistance((float)-dx,(float)dy/fireHeight(p),(float)-dz);
                    drawFlame(false,1F,order);
                    drawFlame(true,1F,order);
                }
                var order=VertexSorting.byDistance((float)-dx,(float)-dy/fireHeight(p),(float)-dz);
                drawFlame(false,0F,order);
                // Finish each site with its restrained additive halo.
                drawFlame(true,0F,order);
            }
        } finally {
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
        }
    }

    private static final ByteBufferBuilder FLAME_INDICES = new ByteBufferBuilder(4096);

    private static void drawFlame(boolean glow,float mirror,VertexSorting order) {
        ShaderInstance shader = glow ? fireGlowShader : fireShader;
        // The shader emits premultiplied RGB. Preserve accumulated alpha for the realm crossfade.
        var destination = glow ? GlStateManager.DestFactor.ONE : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA;
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, destination,
                GlStateManager.SourceFactor.ONE, destination);
        shader.safeGetUniform("Mirror").set(mirror);
        RenderSystem.setShader(() -> shader);
        BufferBuilder b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (int i = 0; i < RIBBONS.length; i += 5) {
            b.addVertex(RIBBONS[i], RIBBONS[i + 1], RIBBONS[i + 2]).setUv(RIBBONS[i + 3], RIBBONS[i + 4]);
        }
        try (var mesh = b.buildOrThrow()) {
            mesh.sortQuads(FLAME_INDICES, order);
            BufferUploader.drawWithShader(mesh);
        }
    }
    private static final float[] RIBBONS = createRibbons();

    private static float[] createRibbons() {
        float[] data = new float[3 * 12 * 8 * 4 * 5];
        int offset = 0;
        for (int ribbon = 0; ribbon < 3; ribbon++) {
            for (int row = 0; row < 12; row++) for (int col = 0; col < 8; col++) {
                ribbonVertex(data, offset, ribbon, col / 8F, row / 12F);
                ribbonVertex(data, offset + 5, ribbon, (col + 1) / 8F, row / 12F);
                ribbonVertex(data, offset + 10, ribbon, (col + 1) / 8F, (row + 1) / 12F);
                ribbonVertex(data, offset + 15, ribbon, col / 8F, (row + 1) / 12F);
                offset += 20;
            }
        }
        return data;
    }

    private static void ribbonVertex(float[] data, int offset, int ribbon, float u, float y) {
        float angle=ribbon*Mth.PI/3;
        float across=(u-.5F)*.92F;
        float curl=Mth.sin(y*Mth.PI)*(.21F*Mth.sin(u*Mth.PI*2+ribbon*1.7F)
                +.12F*Mth.sin(y*Mth.PI*2+ribbon));
        float radius=Mth.sqrt(across*across+curl*curl);
        if(radius>.48F) { across*=.48F/radius; curl*=.48F/radius; }
        float x=.5F+Mth.cos(angle)*across-Mth.sin(angle)*curl;
        float z=.5F+Mth.sin(angle)*across+Mth.cos(angle)*curl;
        data[offset] = x;
        data[offset + 1] = y * (1 - ribbon * .025F);
        data[offset + 2] = z;
        data[offset + 3] = u + ribbon * 2;
        data[offset + 4] = 1 - y;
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
