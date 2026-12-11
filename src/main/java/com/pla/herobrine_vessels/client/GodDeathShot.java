package com.pla.herobrine_vessels.client;

import com.pla.annoyinglib.client.camera.CinematicCameraController.ShotFrame;
import com.pla.annoyinglib.client.camera.CinematicCameraController.ShotPath;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

final class GodDeathShot implements ShotPath {
    private int startAge = -1;
    private Vec3 lastCapePosition;

    @Override
    public Vec3 refocusTarget(ClientboundCinematicCamera request, Vec3 fallback) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(request.subjectId()) instanceof HerobrineEntity god) {
            if (level.getEntity(god.rewardEntityId()) instanceof ItemEntity reward) return reward.position().add(0, .24, 0);
            return god.position().add(0, 1.32, 0);
        }
        return fallback;
    }

    @Override
    public boolean acceptsDyingSubject(Entity entity) {
        return entity instanceof HerobrineEntity god && god.isRealmBoss() && god.isDeadOrDying();
    }

    @Override
    public int durationFromSubjectTicks(ClientboundCinematicCamera request) {
        if (Minecraft.getInstance().level.getEntity(request.subjectId()) instanceof HerobrineEntity god) {
            return Math.max(1, HerobrineEntity.DEATH_SCENE_TICKS - god.dissolutionTicks());
        }
        return 0;
    }

    @Override
    public ShotFrame frame(ClientboundCinematicCamera request, long elapsedMillis) {
        Minecraft mc = Minecraft.getInstance();
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        Vec3 focus = request.focus();
        double elapsed = elapsedMillis / 50.0;
        if (mc.level.getEntity(request.subjectId()) instanceof HerobrineEntity god) {
            if (startAge < 0) startAge = Math.max(0, god.dissolutionTicks() - (int)elapsed);
            Vec3 origin = god.getPosition(partial);
            double facing = Math.toRadians(request.facingYaw());
            focus = origin.add(.35 * Math.sin(facing), 1.32, -.35 * Math.cos(facing));
            if (mc.level.getEntity(god.rewardEntityId()) instanceof ItemEntity reward) {
                lastCapePosition = reward.getPosition(partial).add(0, .24, 0);
            }
            if (lastCapePosition != null) {
                focus = focus.lerp(lastCapePosition, ease((startAge + elapsed - HerobrineEntity.DEATH_DURATION) / 14));
            }
        }
        double tick = elapsed + Math.max(0, startAge);
        double front = ease(tick / 65);
        double rise = ease((tick - 55) / 80);
        double descend = ease((tick - 130) / 63);
        double reveal = ease((tick - 183) / 37);
        double drift = ease((tick - 220) / 76);
        // The authored head tilts up and back. Cross its visible face during the rising arc.
        double angle = 86 + 91 * front + 48 * rise + 30 * descend - 86 * reveal - 22 * drift;
        double radius = 6.5 - 2.4 * front + 3.3 * rise - 1.5 * descend - 4.35 * reveal;
        double height = .25 + 2.65 * front + 4 * rise - 8.2 * descend + 1.65 * reveal;
        double yaw = Math.toRadians(request.facingYaw() + angle);
        return new ShotFrame(focus, focus.add(-Math.sin(yaw) * radius, height, Math.cos(yaw) * radius));
    }

    private static double ease(double t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }
}
