package com.pla.herobrine_vessels.client.renderer;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.pla.herobrine_vessels.HerobrineVessels;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import java.io.IOException;

@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class DragonThunderRenderType extends RenderType {
    private static ShaderInstance shader;
    public static final RenderType BOLT = create("dragon_thunder_bolt", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 32768, false, false, CompositeState.builder()
                    .setShaderState(RENDERTYPE_LIGHTNING_SHADER).setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setCullState(NO_CULL).setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));
    public static final RenderType IMPACT = create("dragon_thunder_impact", DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS, 32768, false, false, CompositeState.builder()
                    .setShaderState(new ShaderStateShard(() -> shader)).setTransparencyState(PhaseVfxShaders.ALPHA_WEIGHTED_ADDITIVE)
                    .setCullState(NO_CULL).setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    private DragonThunderRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int size,
                                   boolean crumbling, boolean sorted, Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sorted, setup, clear);
    }

    @SubscribeEvent public static void shaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID,
                "dragon_thunder_impact"), DefaultVertexFormat.POSITION_TEX_COLOR), value -> shader = value);
    }
}
