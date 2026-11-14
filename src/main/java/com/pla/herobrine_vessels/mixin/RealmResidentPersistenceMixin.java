package com.pla.herobrine_vessels.mixin;

import com.pla.herobrine_vessels.world.VesselsRealmPopulation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class RealmResidentPersistenceMixin {
    // Keep shouldBeSaved() intact: vanilla also uses it to select entities for
    // unloading. Suppress only the actual NBT write, including passenger saves.
    @Inject(method = "saveAsPassenger", at = @At("HEAD"), cancellable = true)
    private void herobrineVessels$ephemeralRealmCrowd(CompoundTag tag, CallbackInfoReturnable<Boolean> cir) {
        if (VesselsRealmPopulation.isAmbient((Entity)(Object)this)) cir.setReturnValue(false);
    }
}
