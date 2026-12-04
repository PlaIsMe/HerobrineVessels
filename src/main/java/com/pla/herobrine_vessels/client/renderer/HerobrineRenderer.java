package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.annoyinglib.client.cape.PhysicsCapeLayer;
import com.pla.annoyinglib.client.speech.TalkingMouthProfiles;
import com.pla.annoyinglib.client.speech.RigTalkingMouthLayer;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Existing authored skin and emissive eyes, with independently simulated red cloth. */
public final class HerobrineRenderer extends RigMobRenderer<HerobrineEntity> {
    private static final ResourceLocation SKIN = ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "textures/entities/herobrine.png");

    public HerobrineRenderer(EntityRendererProvider.Context context) {
        super(context); addLayer(new HerobrineEyesLayer<>(this));
        addLayer(new RigTalkingMouthLayer<>(this, TalkingMouthProfiles.DEFAULT_MOUTH));
        addLayer(new PhysicsCapeLayer<>(this, HerobrineCapeCloth.TYPE, HerobrineCapeCloth.TEXTURE,
                entity -> true, HerobrineCapeCloth.ATTACHMENT));
    }

    @Override public ResourceLocation getTextureLocation(HerobrineEntity entity) { return SKIN; }
    @Override protected float getFlipDegrees(HerobrineEntity entity) { return 0; }

    @Override public void render(HerobrineEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.isInvisible()) return;
        // God flies sideways/backwards without turning his torso away from his casting target.
        entity.yBodyRotO = entity.yRotO;
        entity.yBodyRot = entity.getYRot();
        entity.yHeadRotO = entity.yRotO;
        entity.yHeadRot = entity.getYRot();
        if (entity.dissolutionTicks() > 0) {
            float progress = Math.min(1, (entity.dissolutionTicks() + partial) / HerobrineEntity.DEATH_DURATION);
            if (progress >= 1) return;
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(entity.tickCount * .15F) * progress * 8));
            super.render(entity, yaw, partial, pose, type -> new GodDissolution(buffers.getBuffer(type), progress), 15728880);
            pose.popPose();
            GodDissolution.rays(pose, buffers, progress, entity.tickCount + partial);
        } else super.render(entity, yaw, partial, pose, buffers, light);
    }

}
