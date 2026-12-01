package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.annoyinglib.client.speech.RigTalkingMouthLayer;
import com.pla.annoyinglib.client.speech.TalkingMouthProfiles;
import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class HerobrineGregRenderer extends RigMobRenderer<HerobrineGregEntity> {

    public HerobrineGregRenderer(Context context) {
        super(context);
        addLayer(new HerobrineEyesLayer<>(this, HerobrineGregRenderer::usesHerobrineSkin));
        addLayer(new RigTalkingMouthLayer<>(this, TalkingMouthProfiles.DEFAULT_MOUTH));
    }

    public static boolean usesHerobrineSkin(HerobrineGregEntity entity) {
        return (entity.isUseHerobrineTexture() || entity.isSupportingHerobrine()) && !entity.isHooked();
    }

    public @NotNull ResourceLocation getTextureLocation(HerobrineGregEntity herobrineGregEntity) {
        if (usesHerobrineSkin(herobrineGregEntity)) {
            return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/greg_herobrine.png");
        } else {
            return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/greg.png");
        }
    }
}
