package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.herobrine_vessels.client.model.ModelHerobrineMeteorite;
import com.pla.herobrine_vessels.entity.HerobrineMeteoriteEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class HerobrineMeteoriteRenderer extends MobRenderer<HerobrineMeteoriteEntity, ModelHerobrineMeteorite<HerobrineMeteoriteEntity>> {

    public HerobrineMeteoriteRenderer(Context context) {
        super(context, new ModelHerobrineMeteorite<>(context.bakeLayer(ModelHerobrineMeteorite.LAYER_LOCATION)), 0.0F);
    }

    public @NotNull ResourceLocation getTextureLocation(@NotNull HerobrineMeteoriteEntity meteorite) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/herobrine_meteorite.png");
    }

    protected boolean isShaking(@NotNull HerobrineMeteoriteEntity meteorite) {
        return true;
    }
}
