package com.pla.herobrine_vessels.event;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.renderer.PortalGlow;
import com.pla.herobrine_vessels.client.renderer.WorldVfxPass;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.multiplayer.ClientLevel;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class NoVfxPortalEvent {

    private static final int FULL_BRIGHT_LIGHT = LightTexture.pack(15, 15);
    private static final float PORTAL_HALF_SIZE = 2.5F;

    private static final int GROW_TICKS = 20;
    private static final int SHRINK_TICKS = 20;

    private static final List<PortalInstance> ACTIVE = new ArrayList<>();
    private static ClientLevel portalLevel;

    private NoVfxPortalEvent() {}

    public static void spawn(Vec3 pos, int holdTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (portalLevel != mc.level) { ACTIVE.clear(); portalLevel = mc.level; }
        if (ACTIVE.size() >= 32) ACTIVE.remove(0);
        ACTIVE.add(new PortalInstance(pos, mc.level.getGameTime(), holdTicks));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level != portalLevel) {
            ACTIVE.clear();
            portalLevel = mc.level;
            return;
        }

        long nowTick = mc.level.getGameTime();
        Iterator<PortalInstance> it = ACTIVE.iterator();
        while (it.hasNext()) {
            PortalInstance p = it.next();
            if (p.isExpired(nowTick)) { it.remove(); continue; }
        }
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent e) {
        // Shaderpack world passes suppress custom shaders. Draw after their composition,
        // retaining the world's depth buffer and our original textured blend contract.
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ACTIVE.isEmpty()) return;

        try (var pass = new WorldVfxPass(e)) {
            PoseStack poseStack = pass.pose;
            Vec3 cam = e.getCamera().getPosition();
            float partial = e.getPartialTick();

            poseStack.pushPose();
            poseStack.translate(-cam.x, -cam.y, -cam.z);

            MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();

            long nowTick = mc.level.getGameTime();
            for (PortalInstance p : ACTIVE) {
                float time = (nowTick - p.startTick) + partial;
                renderPortal(poseStack, buffer, p.pos, time, p.holdTicks);
            }

            buffer.endBatch(PortalGlow.LIGHT);

            poseStack.popPose();
        }
    }

    private static void renderPortal(PoseStack poseStack,
                                     MultiBufferSource bufferSource,
                                     Vec3 basePos,
                                     float animationTime,
                                     int holdTicks) {


        float scale = computeScale(animationTime, holdTicks);
        scale = Math.max(0.001F, scale);

        int alpha = Mth.clamp((int) (255F * Mth.clamp(scale * 1.1F, 0F, 1F)), 0, 255);

        poseStack.pushPose();

        poseStack.translate(basePos.x, basePos.y + 0.015, basePos.z);
        poseStack.scale(scale, 1.0F, scale);

        poseStack.mulPose(Axis.XP.rotationDegrees(90));
        PortalGlow.draw(poseStack, bufferSource, PORTAL_HALF_SIZE, animationTime, alpha / 255F);
        poseStack.popPose();
    }

    private static float computeScale(float t, int holdTicks) {
        if (t <= GROW_TICKS) {
            float p = t / (float) GROW_TICKS;
            return easeOutCubic(p);
        }
        float shrinkProgress = (t - GROW_TICKS - holdTicks) / (float) SHRINK_TICKS;
        return 1.0F - easeInCubic(Mth.clamp(shrinkProgress, 0F, 1F));
    }

    private static float easeOutCubic(float x) { return 1.0F - (float) Math.pow(1.0F - x, 3); }
    private static float easeInCubic(float x)  { return x * x * x; }

    private static final class PortalInstance {
        final Vec3 pos;
        final long startTick;
        final int holdTicks;
        final int durationTicks;

        PortalInstance(Vec3 pos, long startTick, int holdTicks) {
            this.pos = pos;
            this.startTick = startTick;
            this.holdTicks = holdTicks;
            this.durationTicks = GROW_TICKS + holdTicks + SHRINK_TICKS;
        }

        boolean isExpired(long nowTick) {
            return (nowTick - startTick) > durationTicks;
        }
    }
}
