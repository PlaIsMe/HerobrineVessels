package com.pla.herobrine_vessels.client.engine;

import com.pla.herobrine_vessels.client.renderer.VoidMobCutRenderer;
import com.pla.herobrine_vessels.mixin.client.VoidCutCameraAccessor;
import com.pla.herobrine_vessels.util.VoidLiftMotion;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Adds the severed upper body's displacement to the already-selected player camera. */
public final class VoidCutCamera {
    private VoidCutCamera() {}

    public static Vec3 offset(float age, float lift, float tilt, double eyeAboveCut) {
        if (age <= 0 || age >= VoidLiftMotion.DURATION) return Vec3.ZERO;
        double angle = Math.toRadians(VoidLiftMotion.roll(age, tilt));
        double shake = shake(age) * 0.018;
        return new Vec3(-Math.sin(angle) * eyeAboveCut + Math.sin(age * 2.3) * shake,
                VoidLiftMotion.height(age, lift) + (Math.cos(angle) - 1) * eyeAboveCut + Math.sin(age * 2.9) * shake,
                Math.cos(age * 1.9) * shake);
    }

    public static float shake(float age) {
        if (age <= 0 || age >= VoidLiftMotion.DURATION) return 0;
        float opening = Mth.clamp(age / 2, 0, 1) * Mth.clamp(1 - age / 12, 0, 1);
        float landing = age > VoidLiftMotion.RELEASE ? (float) Math.sin((age - VoidLiftMotion.RELEASE) / VoidLiftMotion.FALL_TICKS * Math.PI) : 0;
        return opening + landing * 0.7F;
    }

    public static Vector3f lean(float yaw, float pitch, float roll, float angle) {
        // The upper mesh rotates about world Z. Compose with the current view so front/back and sideways views agree.
        Quaternionf orientation = new Quaternionf().rotationYXZ((float) Math.PI - yaw * Mth.DEG_TO_RAD,
                -pitch * Mth.DEG_TO_RAD, -roll * Mth.DEG_TO_RAD);
        Vector3f euler = new Quaternionf().rotationZ(angle * Mth.DEG_TO_RAD).mul(orientation)
                .getEulerAnglesYXZ(new Vector3f());
        return new Vector3f(yaw + Mth.wrapDegrees(180F - euler.y * Mth.RAD_TO_DEG - yaw),
                -euler.x * Mth.RAD_TO_DEG, -euler.z * Mth.RAD_TO_DEG);
    }

    public static void apply(Camera camera, float partialTick) {
        var mc = Minecraft.getInstance();
        var cut = VoidMobCutRenderer.localPlayerCut();
        if (cut == null || mc.player == null || camera.getEntity() != mc.player) return;
        float age = mc.player.level().getGameTime() - cut.start() + partialTick;
        Vec3 offset = offset(age, cut.lift(), cut.tilt(), mc.player.getEyeHeight() - cut.cutHeight());
        if (offset.lengthSqr() == 0) return;
        Vec3 original = camera.getPosition(), desired = original.add(offset);
        var hit = mc.player.level().clip(new ClipContext(original, desired, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.MISS) desired = hit.getLocation().subtract(offset.normalize().scale(0.05));
        var accessor = (VoidCutCameraAccessor) camera;
        accessor.vessels$setCutCameraPosition(desired);
        Vector3f lean = lean(camera.getYRot(), camera.getXRot(), camera.getRoll(), VoidLiftMotion.roll(age, cut.tilt()));
        float shake = shake(age);
        accessor.vessels$setCutCameraRotation(lean.x,
                lean.y + Mth.sin(age * 2.1F) * shake * 0.45F,
                lean.z + Mth.sin(age * 1.7F) * shake * 0.7F);
    }
}
