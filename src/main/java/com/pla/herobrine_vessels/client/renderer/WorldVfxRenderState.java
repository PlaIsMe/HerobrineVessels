package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.BlendMode;
import com.mojang.blaze3d.systems.RenderSystem;
import com.pla.herobrine_vessels.mixin.client.BlendModeAccessor;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.MemoryStack;

/** Restores draw state when a world effect renders immediately inside another pass. */
public final class WorldVfxRenderState implements AutoCloseable {
    private final ShaderInstance shader = RenderSystem.getShader();
    private final float[] shaderColor = RenderSystem.getShaderColor().clone();
    private final int activeTexture = GlStateManager._getActiveTexture();
    private final int[] shaderTextures;
    private final int[] boundTextures;
    private final int program = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
    private final BlendMode blendMode = BlendModeAccessor.getLastApplied();
    private final boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
    private final int sourceColor = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
    private final int destinationColor = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
    private final int sourceAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
    private final int destinationAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
    private final int colorEquation = GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB);
    private final int alphaEquation = GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA);
    private final boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
    private final boolean depthWrite = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
    private final int depthFunction = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
    private final boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
    private final boolean red;
    private final boolean green;
    private final boolean blue;
    private final boolean alpha;

    public WorldVfxRenderState() {
        this(1);
    }

    WorldVfxRenderState(int textureUnitCount) {
        shaderTextures = new int[textureUnitCount];
        boundTextures = new int[textureUnitCount];
        for (int unit = 0; unit < textureUnitCount; unit++) {
            shaderTextures[unit] = RenderSystem.getShaderTexture(unit);
            RenderSystem.activeTexture(GL13.GL_TEXTURE0 + unit);
            boundTextures[unit] = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        }
        RenderSystem.activeTexture(activeTexture);
        try (var stack = MemoryStack.stackPush()) {
            var mask = stack.malloc(4);
            GL11.glGetBooleanv(GL11.GL_COLOR_WRITEMASK, mask);
            red = mask.get(0) != 0;
            green = mask.get(1) != 0;
            blue = mask.get(2) != 0;
            alpha = mask.get(3) != 0;
        }
    }

    @Override public void close() {
        if (depthTest) RenderSystem.enableDepthTest();
        else RenderSystem.disableDepthTest();
        RenderSystem.depthFunc(depthFunction);
        RenderSystem.depthMask(depthWrite);
        RenderSystem.colorMask(red, green, blue, alpha);
        if (cull) RenderSystem.enableCull();
        else RenderSystem.disableCull();

        GL20.glBlendEquationSeparate(colorEquation, alphaEquation);
        RenderSystem.blendFuncSeparate(sourceColor, destinationColor, sourceAlpha, destinationAlpha);
        if (blend) RenderSystem.enableBlend();
        else RenderSystem.disableBlend();
        // Keep Blaze3D's shader blend cache in sync with the restored GL state.
        BlendModeAccessor.setLastApplied(blendMode);

        RenderSystem.setShaderColor(shaderColor[0], shaderColor[1], shaderColor[2], shaderColor[3]);
        for (int unit = 0; unit < shaderTextures.length; unit++) {
            RenderSystem.setShaderTexture(unit, shaderTextures[unit]);
            RenderSystem.activeTexture(GL13.GL_TEXTURE0 + unit);
            RenderSystem.bindTexture(boundTextures[unit]);
        }
        RenderSystem.activeTexture(activeTexture);
        RenderSystem.setShader(() -> shader);
        GlStateManager._glUseProgram(program);
    }
}
