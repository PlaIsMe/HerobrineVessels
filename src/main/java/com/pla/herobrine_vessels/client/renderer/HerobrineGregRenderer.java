package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class HerobrineGregRenderer extends RigMobRenderer<HerobrineGregEntity> {

    public HerobrineGregRenderer(Context context) {
        super(context);
    }

    public @NotNull ResourceLocation getTextureLocation(HerobrineGregEntity herobrineGregEntity) {
        if ((herobrineGregEntity.isUseHerobrineTexture() || herobrineGregEntity.isSupportingHerobrine()) && !herobrineGregEntity.isHooked()) {
            return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/transporter_herobrine.png");
        } else {
            return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/greg.png");
        }
    }
}
