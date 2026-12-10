package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.pla.herobrine_vessels.HerobrineVessels;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.io.IOException;

/** Own the alpha/blend contract instead of borrowing shaderpack-replaced vanilla programs. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PhaseVfxShaders {
    private PhaseVfxShaders() {}
    public static ShaderInstance strands, strandGlow, portal, warden;

    @SubscribeEvent public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("phase_strands"),
                DefaultVertexFormat.POSITION_COLOR), s -> strands = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("phase_strand_glow"),
                DefaultVertexFormat.POSITION_COLOR), s -> strandGlow = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("phase_portal"),
                DefaultVertexFormat.NEW_ENTITY), s -> portal = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("warden_glow"),
                DefaultVertexFormat.POSITION_COLOR_TEX), s -> warden = s);
    }
    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, path);
    }
}
