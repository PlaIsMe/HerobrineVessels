package com.pla.herobrine_vessels.mixin;

import com.pla.annoyinglib.util.ForceTickEntityManager;
import com.pla.herobrine_vessels.world.VesselsRealmPopulation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ambient crowds must not keep the chunks they are meant to unload alive. */
@Mixin(value = ForceTickEntityManager.class, remap = false)
public abstract class RealmResidentForceTickMixin {
    @Inject(method = "eligible", at = @At("HEAD"), cancellable = true, remap = false)
    private static void herobrineVessels$excludeAmbientCrowd(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (VesselsRealmPopulation.isAmbient(entity)) cir.setReturnValue(false);
    }
}
