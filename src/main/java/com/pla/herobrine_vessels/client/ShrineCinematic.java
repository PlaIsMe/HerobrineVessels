package com.pla.herobrine_vessels.client;

import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.config.HerobrineVesselsClientConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public final class ShrineCinematic implements CinematicCameraController.ShotPath {
    private static final ShrineCinematic PATH = new ShrineCinematic();
    private static final double DISTANCE = 3.75;
    private static final int RISE_MILLIS = 3200;

    private ShrineCinematic() {}

    public static void handle(ClientboundCinematicCamera shot) {
        if (shot.durationTicks() == 0) CinematicCameraController.cancelForSubject(shot.subjectUuid());
        else CinematicCameraController.offer(shot, true, PATH, HerobrineVesselsClientConfig.HEROBRINE_RITUAL.get());
    }

    public static boolean isViewing(UUID subject) {
        return CinematicCameraController.isViewing(subject, PATH);
    }

    @Override
    public CinematicCameraController.ShotFrame frame(ClientboundCinematicCamera request, long elapsedMillis) {
        double t = Mth.clamp(elapsedMillis / (double) RISE_MILLIS, 0, 1);
        double lift = 0.7 * t * t * (3 - 2 * t);
        double yaw = Math.toRadians(request.facingYaw());
        Vec3 focus = request.focus().add(0, -0.80 + lift * .85, 0);
        Vec3 position = request.focus().add(-Math.sin(yaw) * DISTANCE, -0.32 + lift, Math.cos(yaw) * DISTANCE);
        return new CinematicCameraController.ShotFrame(focus, position);
    }

}
