package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.annoyinglib.clazz.RigMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import com.pla.herobrine_vessels.entity.HerobrineCloneEntity;
import org.jetbrains.annotations.NotNull;

public class HerobrineCloneRenderer extends RigMobRenderer<HerobrineCloneEntity> {

    public HerobrineCloneRenderer(Context context) {
        super(context);
        addLayer(new VesselEyesLayer<>(this));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull HerobrineCloneEntity herobrineCloneEntity) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/herobrine.png");
    }
}
