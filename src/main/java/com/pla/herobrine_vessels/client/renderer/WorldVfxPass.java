package com.pla.herobrine_vessels.client.renderer;


import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Post-composite world VFX with the original camera, including cinematic roll. */
public final class WorldVfxPass implements AutoCloseable {
    private final Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
    private final VertexSorting previousSorting = RenderSystem.getVertexSorting();
    public final PoseStack pose = new PoseStack();


    public WorldVfxPass(RenderLevelStageEvent event) {
        pose.mulPose(event.getModelViewMatrix());
        Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
        RenderSystem.getModelViewStack().pushMatrix();
        RenderSystem.getModelViewStack().identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
    }

    @Override public void close() {
        RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.applyModelViewMatrix();
    }
}
