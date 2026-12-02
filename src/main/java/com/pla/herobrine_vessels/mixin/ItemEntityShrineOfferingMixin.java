package com.pla.herobrine_vessels.mixin;

import com.pla.herobrine_vessels.world.RealmProgression;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class ItemEntityShrineOfferingMixin {
    @Inject(method = "fireImmune", at = @At("HEAD"), cancellable = true)
    private void herobrineVessels$protectShrineOffering(CallbackInfoReturnable<Boolean> callback) {
        if (RealmProgression.protectsShrineOffering((ItemEntity) (Object) this)) callback.setReturnValue(true);
    }
}
