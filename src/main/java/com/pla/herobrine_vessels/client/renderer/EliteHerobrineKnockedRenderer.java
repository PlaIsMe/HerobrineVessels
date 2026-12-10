package com.pla.herobrine_vessels.client.renderer;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.client.animation.RigClientAnimationState;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;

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
    public void render(EliteHerobrineKnockedEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float age=entity.consumptionAge(partial);
        if (age < 0) { super.render(entity,yaw,partial,pose,buffers,light); return; }
        if (age>=com.pla.herobrine_vessels.entity.AvWarden.CONSUMED_TICK) return;
        var offset=entity.consumptionRenderPosition(partial).subtract(entity.getPosition(partial));
        pose.pushPose();pose.translate(offset.x,offset.y,offset.z);
        RigClientAnimationState.withPose(entity, RigAnimationId.WARDEN_CONSUMED_ELITE, age,
                () -> super.render(entity,yaw,partial,pose,buffers,light));
        pose.popPose();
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
