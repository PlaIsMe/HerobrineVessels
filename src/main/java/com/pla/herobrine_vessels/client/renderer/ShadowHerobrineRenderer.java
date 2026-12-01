package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.annoyinglib.client.speech.MobSpeechClient;
import com.pla.annoyinglib.client.speech.RigTalkingMouthLayer;
import com.pla.annoyinglib.client.speech.TalkingMouthProfiles;
import com.pla.herobrine_vessels.entity.ShadowHerobrineEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class ShadowHerobrineRenderer extends RigMobRenderer<HerobrineMob> {
    private static final ResourceLocation SHADOW_SKIN = ResourceLocation.fromNamespaceAndPath(
            HerobrineVessels.MOD_ID, "textures/entities/dark_shadow_herobrine.png");
    private static final ResourceLocation SPEAKING_SKIN = ResourceLocation.fromNamespaceAndPath(
            HerobrineVessels.MOD_ID, "textures/entities/dark_shadow_herobrine_speaking.png");
    private static final ResourceLocation CLONE_SKIN = ResourceLocation.fromNamespaceAndPath(
            HerobrineVessels.MOD_ID, "textures/entities/shadow_herobrine.png");

    public ShadowHerobrineRenderer(Context context) {
        super(context); addLayer(new HerobrineEyesLayer<>(this));
        addLayer(new RigTalkingMouthLayer<>(this, TalkingMouthProfiles.DEFAULT_MOUTH));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull HerobrineMob entity) {
        if (!(entity instanceof ShadowHerobrineEntity)) return CLONE_SKIN;
        // Match the mouth layer's fade, including closed-mouth pauses within a line.
        var shape = MobSpeechClient.faceShape(entity);
        return !entity.isBaby() && shape != null && shape.weight() > 0 ? SPEAKING_SKIN : SHADOW_SKIN;
    }
}
