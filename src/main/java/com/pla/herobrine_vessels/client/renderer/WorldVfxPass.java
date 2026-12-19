package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.pla.herobrine_vessels.HerobrineVessels;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

/** Post-composite world VFX with the original camera, including cinematic roll. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class WorldVfxPass implements AutoCloseable {
    private static final Matrix4f view = new Matrix4f();
    private final Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    private final VertexSorting previousSorting = RenderSystem.getVertexSorting();
    private final int previousDrawFramebuffer = GlStateManager.getBoundFramebuffer();
    private final int previousReadFramebuffer = GlStateManager._getInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
    public final PoseStack pose = new PoseStack();

    @SubscribeEvent public static void captureView(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            view.set(event.getPoseStack().last().pose());
    }

    public WorldVfxPass(RenderLevelStageEvent event) {
        // Forge 1.20.1's AFTER_LEVEL pose contains projection, not the world view.
        pose.mulPoseMatrix(view);
        int worldFramebuffer = Minecraft.getInstance().getMainRenderTarget().frameBufferId;
        if (previousDrawFramebuffer != worldFramebuffer) {
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, worldFramebuffer);
        }
        RenderSystem.getModelViewStack().pushPose();
        RenderSystem.getModelViewStack().setIdentity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
    }

    @Override public void close() {
        RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
        RenderSystem.getModelViewStack().popPose();
        RenderSystem.applyModelViewMatrix();
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, previousDrawFramebuffer);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousReadFramebuffer);
    }
}
