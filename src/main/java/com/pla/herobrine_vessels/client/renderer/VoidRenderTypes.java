package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.pla.herobrine_vessels.HerobrineVessels;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.io.IOException;

@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class VoidRenderTypes extends RenderType {
    private static ShaderInstance cut, slash, glow;
    public static final RenderType CUT = create("void_cut_surface", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
            32768, false, false, CompositeState.builder().setShaderState(new ShaderStateShard(() -> cut))
                    .setCullState(CULL).setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_DEPTH_WRITE).createCompositeState(false));
    public static final RenderType SLASH = create("void_pressure_body", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
            4096, false, true, CompositeState.builder().setShaderState(new ShaderStateShard(() -> slash))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    public static final RenderType GLOW = create("void_pressure_glow", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
            4096, false, true, CompositeState.builder().setShaderState(new ShaderStateShard(() -> glow))
                    .setTransparencyState(PhaseVfxShaders.PREMULTIPLIED_ADDITIVE).setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    private VoidRenderTypes() { super("void_unused", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, false, () -> {}, () -> {}); }
    @SubscribeEvent public static void shaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("void_cut"), DefaultVertexFormat.NEW_ENTITY), s -> cut = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("void_pressure"), DefaultVertexFormat.NEW_ENTITY), s -> slash = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), id("void_pressure_glow"), DefaultVertexFormat.NEW_ENTITY), s -> glow = s);
    }
    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, path); }
}
