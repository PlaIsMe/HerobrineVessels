package com.pla.herobrine_vessels.mixin.client;

import com.pla.annoyinglib.client.animation.RigClientAnimationState;
import com.pla.annoyinglib.client.model.ModelRig;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.herobrine_vessels.client.ShrineCinematic;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ModelRig.class, remap = false)
public abstract class ShrineRigModelMixin {
    @Shadow @Final private ModelPart head;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/Mob;FFFFF)V", at = @At("TAIL"), remap = false)
    private void herobrineVessels$keepShrineFaceVisible(Mob mob, float swing, float amount, float age, float yaw, float pitch,
                                                       CallbackInfo callback) {
        if (!ShrineCinematic.isViewing(mob.getUUID())) return;
        var animation = RigClientAnimationState.getActive(mob, age);
        if (animation == null || animation.animationId() != RigAnimationId.HEROBRINE_ANIMATE) return;
        // Keep the bow and lift while keeping the eyes in the close shot.
        head.xRot *= .32F;
        ((HumanoidModel<?>) (Object) this).hat.copyFrom(head);
    }
}
