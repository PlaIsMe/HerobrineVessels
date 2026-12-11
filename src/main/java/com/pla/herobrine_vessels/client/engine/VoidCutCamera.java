package com.pla.herobrine_vessels.client.engine;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.renderer.VoidMobCutRenderer;
import com.pla.herobrine_vessels.mixin.client.VoidCutCameraAccessor;
import com.pla.herobrine_vessels.util.VoidLiftMotion;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Adds the severed upper body's displacement to the already-selected player camera. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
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
        Quaternionf view = new Quaternionf().rotationYXZ(-yaw * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD, roll * Mth.DEG_TO_RAD);
        Vector3f euler = new Quaternionf().rotationZ(angle * Mth.DEG_TO_RAD).mul(view).getEulerAnglesYXZ(new Vector3f());
        return new Vector3f(yaw + Mth.wrapDegrees(-euler.y * Mth.RAD_TO_DEG - yaw),
                euler.x * Mth.RAD_TO_DEG, euler.z * Mth.RAD_TO_DEG);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        var mc = Minecraft.getInstance();
        var cut = VoidMobCutRenderer.localPlayerCut();
        if (cut == null || mc.player == null || event.getCamera().getEntity() != mc.player) return;
        float age = (float) (mc.player.level().getGameTime() - cut.start() + event.getPartialTick());
        Vec3 offset = offset(age, cut.lift(), cut.tilt(), mc.player.getEyeHeight() - cut.cutHeight());
        if (offset.lengthSqr() == 0) return;
        Vec3 original = event.getCamera().getPosition(), desired = original.add(offset);
        var hit = mc.player.level().clip(new ClipContext(original, desired, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.MISS) desired = hit.getLocation().subtract(offset.normalize().scale(0.05));
        ((VoidCutCameraAccessor) event.getCamera()).vessels$setCutCameraPosition(desired);
        Vector3f lean = lean(event.getYaw(), event.getPitch(), event.getRoll(), VoidLiftMotion.roll(age, cut.tilt()));
        event.setYaw(lean.x);
        float shake = shake(age);
        event.setPitch(lean.y + Mth.sin(age * 2.1F) * shake * 0.45F);
        event.setRoll(lean.z + Mth.sin(age * 1.7F) * shake * 0.7F);
    }
}
