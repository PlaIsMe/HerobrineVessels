package com.pla.herobrine_vessels.client;

import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.engine.HerobrineTransformationClient;
import com.pla.herobrine_vessels.client.engine.PlayerPossessionClient;
import com.pla.herobrine_vessels.network.ClientboundRealmCinematic;
import com.pla.herobrine_vessels.config.HerobrineVesselsClientConfig;
import com.pla.herobrine_vessels.util.HerobrineTransformation;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Uses the shared ESC-only screen, adding a rising/retreating camera path for realm transitions. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class RealmCinematic {
    private static final Set<UUID> seenDeaths = new HashSet<>();
    private static ClientboundRealmCinematic pending, active;
    private static long queued, started, skipUntil;
    private static long possessionResumeAt;

    @Nullable
    public static ItemEntity featuredCape(ItemStack stack) {
        if (active == null || active.kind() != ClientboundRealmCinematic.GOD_DEATH || !CinematicCameraController.active()) return null;
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(active.shot().subjectId()) instanceof HerobrineEntity god
                && level.getEntity(god.rewardEntityId()) instanceof ItemEntity reward && reward.getItem() == stack) return reward;
        return null;
    }
    public static void queue(ClientboundRealmCinematic message) {
        if (message.kind() == ClientboundRealmCinematic.WARDEN_EAT) {
            WardenEatingCinematic.queue(message.shot());
            return;
        }
        if (message.kind() == ClientboundRealmCinematic.ELITE_SECOND_FORM) {
            EliteSpiritCinematic.queue(message.shot());
            return;
        }
        if (message.kind() < 0 || message.kind() > ClientboundRealmCinematic.INVASION_LEAVE) return;
        // A delayed/duplicate packet must not reopen a scene the viewer skipped.
        if (message.kind() == ClientboundRealmCinematic.GOD_DEATH && seenDeaths.contains(message.shot().subjectUuid())) return;
        pending = message; queued = Util.getMillis();
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance(); long now = Util.getMillis();
        // Synced death state also covers late tracking, restored deaths and a missed camera packet.
        if (mc.level != null && mc.player != null && pending == null && mc.player.tickCount % 10 == 0) {
            for (var entity : mc.level.entitiesForRendering()) {
                if (entity instanceof HerobrineEntity god && god.isRealmBoss() && god.dissolutionTicks() > 0
                        && god.dissolutionTicks() < HerobrineEntity.DEATH_SCENE_TICKS
                        && !seenDeaths.contains(god.getUUID()) && mc.player.distanceToSqr(god) < 64 * 64) {
                    queue(new ClientboundRealmCinematic(new ClientboundCinematicCamera(mc.level.dimension().location(),
                            god.getId(), god.getUUID(), god.getEyePosition(), god.getYRot(),
                            HerobrineEntity.DEATH_SCENE_TICKS - god.dissolutionTicks(), 20, true), ClientboundRealmCinematic.GOD_DEATH));
                    break;
                }
            }
        }
        if (active != null && active.kind() == ClientboundRealmCinematic.POSSESSION
                && !PlayerPossessionClient.watching(active.shot().subjectId())) {
            CinematicCameraController.cancelForSubject(active.shot().subjectUuid());
            active = null;
        }
        if (active != null && !CinematicCameraController.active()) {
            if (mc.level != null && mc.level.dimension().location().equals(active.shot().dimension())
                    && now - started < active.shot().durationTicks() * 38L && active.kind() == 0) skipUntil = now + 15000;
            if (!CinematicCameraController.hasScene(active.shot().subjectUuid())) active = null;
        }
        if (pending == null) return;
        boolean automatic = automatic(pending.kind());
        if (pending.kind() >= ClientboundRealmCinematic.GOD_ARRIVE) {
            // Scheduled arrivals can precede their subject's spawn. The shared UUID path handles that.
            if (now - queued > 8000 || CinematicCameraController.offer(pending.shot(), false, null, automatic)) pending = null;
            return;
        }
        if (pending.kind() == ClientboundRealmCinematic.POSSESSION) {
            if (now - queued >= HerobrineTransformation.DURATION_TICKS * 50L
                    || !PlayerPossessionClient.watching(pending.shot().subjectId())) {
                pending = null;
                return;
            }
            // A combat possession can arrive just before the client's last hurt animation ends.
            if (mc.player == null || !mc.player.isAlive() || automatic && mc.player.hurtTime > 0) return;
        }
        if (now - queued > 8000 || pending.kind() == 1 && now < skipUntil) { pending = null; return; }
        if (mc.player == null || mc.level == null || !mc.player.isAlive()
                || automatic && (mc.player.hurtTime > 0 || mc.screen != null && !CinematicCameraController.active())
                || !mc.level.dimension().location().equals(pending.shot().dimension())
                || !mc.level.hasChunkAt(net.minecraft.core.BlockPos.containing(pending.shot().focus()))) return;
        var subject = mc.level.getEntity(pending.shot().subjectId());
        if (subject == null || !subject.getUUID().equals(pending.shot().subjectUuid())) return;
        if (automatic) {
            CinematicCameraController.cancelForSubject(pending.shot().subjectUuid());
            CinematicCameraController.cancel();
        }
        if (CinematicCameraController.offer(pending.shot(), true,
                pending.kind() == ClientboundRealmCinematic.GOD_DEATH ? new GodDeathShot() : null, automatic)) {
            if (pending.kind() == ClientboundRealmCinematic.GOD_DEATH) seenDeaths.add(pending.shot().subjectUuid());
            active = CinematicCameraController.hasScene(pending.shot().subjectUuid()) ? pending : null;
            started = now;
            possessionResumeAt = -1;
            pending = null;
        }
    }

    private static boolean automatic(int kind) {
        return switch (kind) {
            case 0 -> HerobrineVesselsClientConfig.VESSEL_RETURN.get();
            case 1 -> HerobrineVesselsClientConfig.VESSELS_REALM_ARRIVE.get();
            case 2 -> HerobrineVesselsClientConfig.HEROBRINE_GOD_LEAVE.get();
            case ClientboundRealmCinematic.POSSESSION -> HerobrineVesselsClientConfig.PLAYER_BEING_POSSESSED.get();
            case ClientboundRealmCinematic.GOD_DEATH -> HerobrineVesselsClientConfig.HEROBRINE_GOD_DEATH.get();
            case ClientboundRealmCinematic.GOD_ARRIVE -> HerobrineVesselsClientConfig.HEROBRINE_GOD_ARRIVE.get();
            case ClientboundRealmCinematic.INVASION -> HerobrineVesselsClientConfig.HEROBRINE_INVASION.get();
            case ClientboundRealmCinematic.INVASION_LEAVE -> HerobrineVesselsClientConfig.HEROBRINE_INVASION_LEAVE.get();
            default -> true;
        };
    }

    public static long elapsed(ClientboundCinematicCamera request, long elapsed, long duration) {
        if (active == null || request != active.shot() || active.kind() != ClientboundRealmCinematic.POSSESSION) return elapsed;

        // The shared camera starts returning at 76%. Hold just before that point until
        // the client's crossfade is finished and the spectator camera has the vessel.
        long holdAt = duration * 3 / 4;
        if (elapsed <= holdAt) return elapsed;
        if (possessionResumeAt < 0) {
            if (HerobrineTransformationClient.isTransforming(request.subjectUuid())) return holdAt;
            var camera = Minecraft.getInstance().getCameraEntity();
            if (elapsed < duration + 5000 && (camera == null || !camera.getUUID().equals(request.subjectUuid()))) return holdAt;
            possessionResumeAt = elapsed;
        }
        return holdAt + elapsed - possessionResumeAt;
    }
    private static float smooth(double t) { float v = (float)Mth.clamp(t,0,1); return v*v*(3-2*v); }
    public static CinematicCameraController.CameraPose camera(ClientboundCinematicCamera request, CinematicCameraController.CameraPose fallback) {
        if (active == null || request != active.shot() || active.kind() == ClientboundRealmCinematic.POSSESSION
                || active.kind() == ClientboundRealmCinematic.GOD_DEATH) return fallback;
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
        weight *= CinematicCameraController.entryWeight();
        Vec3 position = fallback.position().lerp(desired,weight);
        Vec3 look = focus.subtract(position);
        float targetYaw = (float)Math.toDegrees(Math.atan2(-look.x,look.z));
        float pitch = (float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance()));
        return new CinematicCameraController.CameraPose(position, fallback.yaw()+Mth.wrapDegrees(targetYaw-fallback.yaw())*weight,
                Mth.lerp(weight,fallback.pitch(),pitch));
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { pending=active=null; skipUntil=0; seenDeaths.clear(); }
}
