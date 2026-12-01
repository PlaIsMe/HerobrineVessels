package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.annoyinglib.clazz.RigMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class TransporterHerobrineRenderer extends RigMobRenderer<HerobrineMob> {

    public TransporterHerobrineRenderer(Context context) {
        super(context); addLayer(new HerobrineEyesLayer<>(this));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull HerobrineMob herobrineMob) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/transporter_herobrine.png");
    }
}
