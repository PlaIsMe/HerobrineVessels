package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

/** Post-composite world VFX with the original camera, including cinematic roll. */
public final class WorldVfxPass implements AutoCloseable {
    private final Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    private final VertexSorting previousSorting = RenderSystem.getVertexSorting();
    private final int previousDrawFramebuffer = GlStateManager._getInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
    private final int previousReadFramebuffer = GlStateManager._getInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
    public final PoseStack pose = new PoseStack();

    public WorldVfxPass(RenderLevelStageEvent event) {
        pose.mulPose(event.getModelViewMatrix());
        int worldFramebuffer = Minecraft.getInstance().getMainRenderTarget().frameBufferId;
        if (previousDrawFramebuffer != worldFramebuffer) {
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, worldFramebuffer);
        }
        RenderSystem.getModelViewStack().pushMatrix();
        RenderSystem.getModelViewStack().identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
    }

    @Override public void close() {
        RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.applyModelViewMatrix();
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, previousDrawFramebuffer);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, previousReadFramebuffer);
    }
}
