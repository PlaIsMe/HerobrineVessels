package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.herobrine_vessels.entity.EliteHerobrineKnockedEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class EliteHerobrineKnockedRenderer extends RigMobRenderer<EliteHerobrineKnockedEntity> {

    public EliteHerobrineKnockedRenderer(Context context) {
        super(context);
        addLayer(new EliteHoodEdgeLayer<>(this));
        addLayer(new HerobrineEyesLayer<>(this));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(EliteHerobrineKnockedEntity eliteHerobrineKnockedEntity) {
        if (eliteHerobrineKnockedEntity.isDeadOrDying()) {
            return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/elite_herobrine_dead.png");
        } else {
            return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/elite_herobrine.png");
        }
    }
}
