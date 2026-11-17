package com.pla.herobrine_vessels.client;

import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.network.ClientboundRealmCinematic;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Uses the shared ESC-only screen, adding a rising/retreating camera path for realm transitions. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class RealmCinematic {
    private static ClientboundRealmCinematic pending, active;
    private static long queued, started, skipUntil;
    public static void queue(ClientboundRealmCinematic message) {
        if (message.kind() < 0 || message.kind() > 2) return;
        pending = message; queued = Util.getMillis();
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance(); long now = Util.getMillis();
        if (active != null && !CinematicCameraController.active()) {
            if (mc.level != null && mc.level.dimension().location().equals(active.shot().dimension())
                    && now - started < active.shot().durationTicks() * 38L && active.kind() == 0) skipUntil = now + 15000;
            active = null;
        }
        if (pending == null) return;
        if (now - queued > 8000 || pending.kind() == 1 && now < skipUntil) { pending = null; return; }
        if (mc.player == null || mc.level == null || mc.screen != null && !CinematicCameraController.active()
                || !mc.level.dimension().location().equals(pending.shot().dimension())
                || !mc.level.hasChunkAt(net.minecraft.core.BlockPos.containing(pending.shot().focus()))) return;
        var subject = mc.level.getEntity(pending.shot().subjectId());
        if (subject == null || !subject.getUUID().equals(pending.shot().subjectUuid())) return;
        CinematicCameraController.cancel();
        CinematicCameraController.startIncludingSpectators(pending.shot());
        if (CinematicCameraController.active()) { active = pending; started = now; pending = null; }
    }
    private static float smooth(double t) { float v = (float)Mth.clamp(t,0,1); return v*v*(3-2*v); }
    public static CinematicCameraController.CameraPose camera(ClientboundCinematicCamera request, CinematicCameraController.CameraPose fallback) {
        if (active == null || request != active.shot()) return fallback;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return fallback;
        double elapsed = (Util.getMillis()-started)/50D, total = request.durationTicks();
        float drift = smooth((elapsed-request.approachTicks()) / Math.max(1,total*.78-request.approachTicks()));
        double yaw = Math.toRadians(request.facingYaw());
        Vec3 forward = new Vec3(-Math.sin(yaw),0,Math.cos(yaw));
        boolean arrival = active.kind() == 1, departure = active.kind() == 2;
        Vec3 focus = request.focus();
        double distance = arrival ? Mth.lerp(drift,6D,24D) : departure ? Mth.lerp(drift,7D,26D) : 6;
        double height = arrival ? Mth.lerp(drift,1.5D,30D) : departure ? Mth.lerp(drift,2D,15D) : 1.5;
        Vec3 desired = focus.add(forward.scale(distance)).add(0,height,0);
        // Keep both the sink and panorama outside terrain, even when the passenger is underground.
        Vec3 direction = desired.subtract(focus).normalize();
        // His own 3x3x3 enclosure must not drag the departure camera into its center.
        Vec3 clipFrom = departure ? focus.add(direction.scale(3)) : focus;
        var hit = mc.level.clip(new ClipContext(clipFrom,desired,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,mc.player));
        if (hit.getType() != HitResult.Type.MISS) desired = hit.getLocation().subtract(desired.subtract(focus).normalize().scale(.3));
        float weight = smooth(elapsed/Math.max(1,request.approachTicks()));
        // The next shot crosses dimensions; hold above the portal instead of easing underground.
        if (active.kind() != 0) weight *= 1-smooth((elapsed-total*.82)/(total*.18));
        Vec3 position = fallback.position().lerp(desired,weight);
        Vec3 look = focus.subtract(position);
        float targetYaw = (float)Math.toDegrees(Math.atan2(-look.x,look.z));
        float pitch = (float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
        return new CinematicCameraController.CameraPose(position, fallback.yaw()+Mth.wrapDegrees(targetYaw-fallback.yaw())*weight,
                Mth.lerp(weight,fallback.pitch(),pitch));
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { pending=active=null; skipUntil=0; }
}
