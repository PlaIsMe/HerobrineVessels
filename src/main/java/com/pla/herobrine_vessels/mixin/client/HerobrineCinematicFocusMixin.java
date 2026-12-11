package com.pla.herobrine_vessels.mixin.client;

import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.herobrine_vessels.client.RealmCinematic;

/** Only the original Herobrine follows a moving focus; Greg's fixed pre-arrival shot is unchanged. */
@Mixin(targets = "com.pla.annoyinglib.client.camera.CinematicCameraController$CinematicScreen", remap = false)
public abstract class HerobrineCinematicFocusMixin {
    @Shadow @Final private ClientboundCinematicCamera request;
    @Shadow private long duration;
    @Shadow private net.minecraft.world.entity.Entity trackedSubject;

    @Inject(method = "elapsed", at = @At("RETURN"), cancellable = true, remap = false)
    private void herobrineVessels$possessionHold(CallbackInfoReturnable<Long> callback) {
        callback.setReturnValue(RealmCinematic.elapsed(request, callback.getReturnValue(), duration));
    }

    @Inject(method = "cameraPose", at = @At("RETURN"), cancellable = true, remap = false)
    private void herobrineVessels$realmShot(Vec3 position, float yaw, float pitch,
            CallbackInfoReturnable<CinematicCameraController.CameraPose> callback) {
        callback.setReturnValue(RealmCinematic.camera(request, callback.getReturnValue()));
    }
    @Redirect(method = "cameraPose", at = @At(value = "INVOKE",
            target = "Lcom/pla/annoyinglib/network/ClientboundCinematicCamera;facingYaw()F"), remap = false)
    private float herobrineVessels$frontOfGod(ClientboundCinematicCamera request) {
        Minecraft client = Minecraft.getInstance();
        if (trackedSubject instanceof HerobrineEntity god
                && god.getUUID().equals(request.subjectUuid())) return god.getYRot();
        return request.facingYaw();
    }
    @Redirect(method = "cameraPose", at = @At(value = "INVOKE",
            target = "Lcom/pla/annoyinglib/network/ClientboundCinematicCamera;focus()Lnet/minecraft/world/phys/Vec3;"), remap = false)
    private Vec3 herobrineVessels$followRise(ClientboundCinematicCamera request) {
        Minecraft client = Minecraft.getInstance();
        if (trackedSubject instanceof HerobrineEntity god
                && god.getUUID().equals(request.subjectUuid()) && god.phase() >= 0) {
            Vec3 focus = god.getPosition(client.getTimer().getGameTimeDeltaPartialTick(false)).add(0, 1.1, 0);
            // Frame the portal while he is underground, then follow him into the air.
            return new Vec3(focus.x, Math.max(request.focus().y, focus.y), focus.z);
        }
        return request.focus();
    }
}
