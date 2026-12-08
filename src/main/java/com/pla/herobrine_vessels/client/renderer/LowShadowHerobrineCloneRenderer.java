package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.herobrine_vessels.entity.LowShadowHerobrineCloneEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class LowShadowHerobrineCloneRenderer extends RigMobRenderer<LowShadowHerobrineCloneEntity> {

    public LowShadowHerobrineCloneRenderer(Context context) {
        super(context);
        addLayer(new VesselEyesLayer<>(this));
        addLayer(new AssistanceHandAnchorLayer(this));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull LowShadowHerobrineCloneEntity lowShadowHerobrineCloneEntity) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/shadow_herobrine.png");
    }
}
