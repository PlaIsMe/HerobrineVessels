package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.annoyinglib.client.speech.RigTalkingMouthLayer;
import com.pla.annoyinglib.client.speech.TalkingMouthProfiles;
import com.pla.herobrine_vessels.entity.ArmoredHerobrineEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class ArmoredHerobrineRenderer extends RigMobRenderer<ArmoredHerobrineEntity> {

    public ArmoredHerobrineRenderer(Context context) {
        super(context); addLayer(new HerobrineEyesLayer<>(this));
        addLayer(new RigTalkingMouthLayer<>(this, TalkingMouthProfiles.DEFAULT_MOUTH));
    }

    public @NotNull ResourceLocation getTextureLocation(@NotNull ArmoredHerobrineEntity armoredHerobrineEntity) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/shadow_herobrine.png");
    }
}
