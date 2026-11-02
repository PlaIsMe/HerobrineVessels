package com.pla.herobrine_vessels.mixin;

import com.pla.herobrine_vessels.util.EndFireEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EndFireEntityMixin implements EndFireEntity {
    @Unique
    private static final String HEROBRINE_VESSELS_END_FIRE_TAG = "AnnoyingVillagersEndFire";
    @Unique
    private static final EntityDataAccessor<Boolean> HEROBRINE_VESSELS_END_FIRE = SynchedEntityData.defineId(Entity.class,EntityDataSerializers.BOOLEAN);

    @Final
    @Shadow
    protected SynchedEntityData entityData;

    @Shadow
    public abstract int getRemainingFireTicks();

    @Shadow
    public abstract Level level();

    @Override
    public boolean herobrineVessels$isEndFireBurning() {
        return this.entityData.get(HEROBRINE_VESSELS_END_FIRE);
    }

    @Override
    public void herobrineVessels$setEndFireBurning(boolean endFireBurning) {
        this.entityData.set(HEROBRINE_VESSELS_END_FIRE,endFireBurning);
    }

    @Inject(method = "<init>",at = @At("TAIL"))
    private void herobrineVessels$defineEndFireData(EntityType<?> pEntityType, Level pLevel, CallbackInfo ci) {
        this.entityData.define(HEROBRINE_VESSELS_END_FIRE,false);
    }

    @Inject(method = "clearFire", at = @At("HEAD"), cancellable = true)
    private void herobrineVessels$preventEndFireExtinguish(CallbackInfo ci) {
        // Water, rain, bubble columns and vanilla clearFire() calls must not extinguish end fire.
        // Do not gate this on remainingFireTicks: the custom flag itself is the authoritative
        // fire type, and checking the tick count caused the short vanilla-fire window.
        if (this.herobrineVessels$isEndFireBurning()) {
            ci.cancel();
        }
    }

    @Inject(method = "baseTick",at = @At("TAIL"))
    private void herobrineVessels$clearExpiredEndFire(CallbackInfo ci) {
        // The server owns expiration. Keeping the client-side flag until the synced update arrives
        // prevents a one-frame/short vanilla-fire fallback immediately after touching end fire.
        if (!this.level().isClientSide
                && this.herobrineVessels$isEndFireBurning()
                && this.getRemainingFireTicks() <= 0) {
            this.herobrineVessels$setEndFireBurning(false);
        }
    }

    @Inject(method = "saveWithoutId",at = @At(value = "INVOKE",target = "Lnet/minecraft/world/entity/Entity;addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"))
    private void herobrineVessels$saveEndFire(CompoundTag tag,CallbackInfoReturnable<CompoundTag> cir) {
        tag.putBoolean(HEROBRINE_VESSELS_END_FIRE_TAG,this.herobrineVessels$isEndFireBurning() && this.getRemainingFireTicks() > 0);
    }

    @Inject(method = "load",at = @At(value = "INVOKE",target = "Lnet/minecraft/world/entity/Entity;readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"))
    private void herobrineVessels$loadEndFire(CompoundTag tag,CallbackInfo ci) {
        this.herobrineVessels$setEndFireBurning(tag.getBoolean(HEROBRINE_VESSELS_END_FIRE_TAG) && this.getRemainingFireTicks() > 0);
    }
}
