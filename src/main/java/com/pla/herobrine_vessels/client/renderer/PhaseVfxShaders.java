package com.pla.herobrine_vessels.client.renderer;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.pla.herobrine_vessels.HerobrineVessels;
import net.minecraft.client.renderer.RenderStateShard.TransparencyStateShard;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import java.io.IOException;

/** Native shaders for the world and realm cinematic effects. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class PhaseVfxShaders {
    static final TransparencyStateShard PREMULTIPLIED_ADDITIVE = additive(
            "vessels_premultiplied_additive", GlStateManager.SourceFactor.ONE);
    static final TransparencyStateShard ALPHA_WEIGHTED_ADDITIVE = additive(
            "vessels_alpha_weighted_additive", GlStateManager.SourceFactor.SRC_ALPHA);

    private PhaseVfxShaders() {}
    public static ShaderInstance strands, strandGlow, portal, warden;

    private static TransparencyStateShard additive(String name, GlStateManager.SourceFactor source) {
        return new TransparencyStateShard(name, () -> {
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(source, GlStateManager.DestFactor.ONE,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        }, () -> {
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        });
    }

    @SubscribeEvent public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("phase_strands"),
                DefaultVertexFormat.POSITION_COLOR), s -> strands = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("phase_strand_glow"),
                DefaultVertexFormat.POSITION_COLOR), s -> strandGlow = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("phase_portal"),
                DefaultVertexFormat.NEW_ENTITY), s -> portal = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("warden_glow"),
                DefaultVertexFormat.POSITION_TEX_COLOR), s -> warden = s);
    }
    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, path);
    }
}
