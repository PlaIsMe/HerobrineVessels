package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.annoyinglib.client.speech.EliteHerobrineMouth;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class EliteHerobrineRenderer extends RigMobRenderer<HerobrineMob> {

    public EliteHerobrineRenderer(Context context) {
        super(context);
        getModel().setCoveredSpeechProfile(EliteHerobrineMouth.PROFILE);
        addLayer(new EliteHoodEdgeLayer<>(this));
        addLayer(new HerobrineEyesLayer<>(this));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull HerobrineMob herobrineMob) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/elite_herobrine.png");
    }
}
