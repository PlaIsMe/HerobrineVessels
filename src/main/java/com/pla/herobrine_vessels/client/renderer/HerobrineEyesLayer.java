package com.pla.herobrine_vessels.client.renderer;

import com.pla.annoyinglib.client.eyes.HerobrineEyeAnimation;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.herobrine_vessels.client.engine.EliteSpiritStage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.pla.annoyinglib.client.eyes.RigAnimatedEyesLayer;
import com.pla.annoyinglib.client.model.ModelRig;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import java.util.function.Predicate;

/** Opt-in white eyes. Low clones retain VesselEyesLayer and their original skin rendering. */
public final class HerobrineEyesLayer<T extends Mob> extends RigAnimatedEyesLayer<T> {
    private static final Profile STANDARD = profile(-4, -3);
    private static final Profile GOD = profile(-4.125F, -3.125F);

    public HerobrineEyesLayer(RenderLayerParent<T, ModelRig<T>> parent) {
        this(parent, entity -> true);
    }

    public HerobrineEyesLayer(RenderLayerParent<T, ModelRig<T>> parent, Predicate<T> enabled) {
        super(parent, entity -> enabled.test(entity) ? forSkin(parent.getTextureLocation(entity)) : null,
                HerobrineEyeAnimation::sample);
    }

    @Override protected int eyeOverlay(T entity, int skinOverlay) {
        return OverlayTexture.NO_OVERLAY;
    }

    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity,
                                 float swing, float amount, float partial, float age, float yaw, float pitch) {
        super.render(pose,buffers,light,entity,swing,amount,partial,age,yaw,pitch);
        if (!(entity instanceof HerobrineMob elite) || entity.isInvisible()) return;
        float time = EliteSpiritStage.rendering() ? EliteSpiritStage.sceneSeconds()
                : elite.isRealmActivation() ? (elite.realmActivationElapsed()+partial)/20F+10.3F
                : elite.isElitePhaseTransition() ? (elite.elitePhaseElapsed()+partial)/20F-3 : -1;
        if (EliteEyeFlare.strength(time)<=0) return;
        pose.pushPose();
        getParentModel().getHead().translateAndRotate(pose);
        EliteEyeFlare.draw(pose,buffers,time);
        pose.popPose();
    }

    public static Profile forSkin(ResourceLocation skin) {
        return switch (skin.getPath()) {
            case "textures/entities/herobrine.png" -> GOD;
            case "textures/entities/shadow_herobrine.png", "textures/entities/dark_shadow_herobrine.png",
                    "textures/entities/dark_shadow_herobrine_speaking.png",
                    "textures/entities/elite_herobrine.png", "textures/entities/transporter_herobrine.png",
                    "textures/entities/greg_herobrine.png",
                    "textures/entities/null.png" -> STANDARD;
            // Human Greg and the knocked vessel's extinguished eyes keep their authored appearance.
            default -> null;
        };
    }

    private static Profile profile(float top, float bottom) {
        return new Profile(new Eye(-3,top,-1,bottom,bottom+16+.25F),
                new Eye(1,top,3,bottom,bottom+16+.25F), true);
    }
}
