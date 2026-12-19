package com.pla.herobrine_vessels.mixin.client;

import com.pla.herobrine_vessels.world.VesselsRealm;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class VesselsRealmCameraMixin {
    @Shadow private BlockGetter level;
    @Shadow public abstract Vec3 getPosition();
    @Shadow public abstract Vector3f getLookVector();

    @Inject(method = "getMaxZoom", at = @At("RETURN"), cancellable = true)
    private void vessels$keepCameraAboveRealmFloor(float requestedDistance, CallbackInfoReturnable<Float> callback) {
        if (!(level instanceof ClientLevel clientLevel) || clientLevel.dimension() != VesselsRealm.KEY) return;
        double eyeY = getPosition().y;
        double downwardPerBlock = getLookVector().y();
        if (eyeY < VesselsRealm.FLOOR_Y || downwardPerBlock <= 0.0) return;

        // The vanilla rays hit the physical block. Keep the camera clear of the mirror just above it.
        double floorClearance = 0.15;
        float floorZoom = (float) Math.max(0.0, (eyeY - VesselsRealm.FLOOR_Y - floorClearance) / downwardPerBlock);
        if (floorZoom < callback.getReturnValueF()) callback.setReturnValue(floorZoom);
    }
}
