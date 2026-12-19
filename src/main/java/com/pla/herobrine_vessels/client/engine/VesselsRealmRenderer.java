package com.pla.herobrine_vessels.client.engine;

import net.neoforged.neoforge.common.util.TriState;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.world.VesselsRealm;
import com.pla.herobrine_vessels.client.renderer.WorldVfxPass;
import com.pla.herobrine_vessels.client.renderer.WorldVfxRenderState;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.bus.api.SubscribeEvent;
import java.util.Comparator;
import java.util.stream.StreamSupport;

/** Opaque charcoal-black foundation with nearby entity reflections projected onto its surface. */
@EventBusSubscriber(modid=HerobrineVessels.MOD_ID,value=Dist.CLIENT)
public final class VesselsRealmRenderer {
    private static final ResourceLocation SKY = ResourceLocation.fromNamespaceAndPath("herobrine_vessels","textures/environment/vessels_sky.png");
    private static boolean reflecting;
    private VesselsRealmRenderer() {}

    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        Minecraft mc=Minecraft.getInstance();
        if(mc.level==null || mc.level.dimension()!=VesselsRealm.KEY) return;
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            try (var state = new WorldVfxRenderState(); var pass = new WorldVfxPass(event);
                    var stack = MemoryStack.stackPush()) {
                // The shaderpack has finished its sky. Replace only unchecked background depth.
                RenderSystem.enableDepthTest();
                RenderSystem.depthFunc(GL11.GL_LEQUAL);
                var depthRange = stack.mallocDouble(2);
                GL11.glGetDoublev(GL11.GL_DEPTH_RANGE, depthRange);
                GL11.glDepthRange(1, 1);
                try {
                    sky(pass.pose);
                    RealmAtmosphereRenderer.sky(pass.pose, event.getPartialTick().getGameTimeDeltaPartialTick(false));
                } finally {
                    GL11.glDepthRange(depthRange.get(0), depthRange.get(1));
                }
                RealmAtmosphereRenderer.fire(event, pass.pose);
            }
        }
        if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS
                && event.getCamera().getPosition().y >= VesselsRealm.FLOOR_Y) {
            PoseStack backingPose = new PoseStack();
            backingPose.mulPose(event.getModelViewMatrix());
            mirrorBacking(backingPose, event.getCamera().getPosition());
        }
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES || reflecting) return;
        Vec3 camera=event.getCamera().getPosition();
        if(camera.y<VesselsRealm.FLOOR_Y) return;
        var buffers=mc.renderBuffers().bufferSource();
        reflecting=true;
        try (var reflection = new RealmReflectionBuffer(buffers, 0.32F, event.getPoseStack().last().pose(),
                (float)(VesselsRealm.FLOOR_Y + 0.004 - camera.y))) {
            var visible=StreamSupport.stream(mc.level.entitiesForRendering().spliterator(),false)
                    .filter(entity -> entity instanceof LivingEntity && !entity.isInvisible()
                            && entity.getY()>=VesselsRealm.FLOOR_Y && entity.distanceToSqr(camera)<=18*18
                            && event.getFrustum().isVisible(entity.getBoundingBox()))
                    .sorted(Comparator.comparingDouble(entity -> entity.distanceToSqr(camera))).limit(6).toList();
            for(Entity entity:visible) {
                float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
                PoseStack pose=event.getPoseStack();
                pose.pushPose();
                try {
                    pose.translate(Mth.lerp(partial,entity.xOld,entity.getX())-camera.x,
                            2*VesselsRealm.FLOOR_Y-Mth.lerp(partial,entity.yOld,entity.getY())-camera.y,
                            Mth.lerp(partial,entity.zOld,entity.getZ())-camera.z);
                    pose.scale(1,-1,1);
                    EntityRenderer<? super Entity> renderer=mc.getEntityRenderDispatcher().getRenderer(entity);
                    renderer.render(entity,Mth.rotLerp(partial,entity.yRotO,entity.getYRot()),partial,pose,reflection,
                            mc.getEntityRenderDispatcher().getPackedLightCoords(entity,partial));
                } finally { pose.popPose(); }
            }
        } finally { reflecting=false; }
        // The world renderer flushes these reflections with its translucent geometry.
    }

    @SubscribeEvent public static void names(RenderNameTagEvent event) {
        if(reflecting || EliteSpiritStage.rendering()
                || event.getEntity() instanceof com.pla.herobrine_vessels.clazz.HerobrineMob elite
                && elite.isElitePhaseTransition() && com.pla.annoyinglib.client.camera.CinematicCameraController.active())
            event.setCanRender(TriState.FALSE);
    }

    public static void mirrorBacking(PoseStack pose,Vec3 camera) { mirrorBacking(pose,camera,1); }
    public static void mirrorBacking(PoseStack pose,Vec3 camera,float brightness) {
        // The floor block leaves its top face to this opaque surface. Reflections project here instead
        // of exposing geometry below it; foreground pillars retain normal occlusion.
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        float y=(float)(VesselsRealm.FLOOR_Y+0.001-camera.y);
        for(float[] point:new float[][]{{-512,-512},{512,-512},{512,512},{-512,512}})
            // A faint violet-black bounce separates black attacks from the floor, without exposing bedrock.
            b.addVertex(pose.last().pose(),point[0],y,point[1]).setColor((int)(22*brightness),(int)(18*brightness),(int)(26*brightness),255);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    public static void sky(PoseStack pose) {
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,SKY);
        RenderSystem.setShaderColor(1,1,1,1);
        BufferBuilder b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        for(int lat=0;lat<16;lat++) for(int lon=0;lon<64;lon++) {
            skyVertex(b,pose,lon/64F,lat/16F);
            skyVertex(b,pose,(lon+1)/64F,lat/16F);
            skyVertex(b,pose,(lon+1)/64F,(lat+1)/16F);
            skyVertex(b,pose,lon/64F,(lat+1)/16F);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }
    private static void skyVertex(BufferBuilder b,PoseStack pose,float u,float v) {
        double a=u*Math.PI*2, elevation=(0.5-v)*Math.PI;
        b.addVertex(pose.last().pose(),(float)(Math.cos(a)*Math.cos(elevation)*100),
                (float)(Math.sin(elevation)*100),(float)(Math.sin(a)*Math.cos(elevation)*100)).setUv(u,v).setColor(255,255,255,255);
    }

    @EventBusSubscriber(modid=HerobrineVessels.MOD_ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void effects(RegisterDimensionSpecialEffectsEvent event) {
            event.register(VesselsRealm.ID,new DimensionSpecialEffects(Float.NaN,false,DimensionSpecialEffects.SkyType.NONE,false,true) {
                @Override public Vec3 getBrightnessDependentFogColor(Vec3 color,float brightness) {return new Vec3(0.24,0.005,0.008);}
                @Override public boolean isFoggyAt(int x,int z) {return false;}
                @Override public float[] getSunriseColor(float time,float partial) {return null;}
                @Override public void adjustLightmapColors(net.minecraft.client.multiplayer.ClientLevel level, float partial,
                        float skyDarken, float flicker, float skyLight, int pixelX, int pixelY, org.joml.Vector3f colors) {
                    // Neutral fill preserves obsidian detail and skin tones beneath the red sky.
                    // Client-side minimum also applies to worlds created with the older dimension settings.
                    colors.set(Math.max(colors.x, 0.78F), Math.max(colors.y, 0.74F), Math.max(colors.z, 0.78F));
                }
            });
        }
    }
}
