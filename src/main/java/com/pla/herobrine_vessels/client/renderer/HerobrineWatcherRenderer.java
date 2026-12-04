package com.pla.herobrine_vessels.client.renderer;

import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.annoyinglib.client.cape.PhysicsCapeLayer;
import com.pla.herobrine_vessels.entity.HerobrineWatcherEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class HerobrineWatcherRenderer extends RigMobRenderer<HerobrineWatcherEntity> {
    private static final ResourceLocation SKIN = ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "textures/entities/herobrine.png");
    public HerobrineWatcherRenderer(EntityRendererProvider.Context context) {
        super(context);
        addLayer(new HerobrineEyesLayer<>(this));
        addLayer(new PhysicsCapeLayer<>(this, HerobrineCapeCloth.TYPE, HerobrineCapeCloth.TEXTURE,
                entity -> true, HerobrineCapeCloth.ATTACHMENT));
    }
    @Override public ResourceLocation getTextureLocation(HerobrineWatcherEntity entity) { return SKIN; }
    @Override protected boolean shouldShowName(HerobrineWatcherEntity entity) { return false; }
}
