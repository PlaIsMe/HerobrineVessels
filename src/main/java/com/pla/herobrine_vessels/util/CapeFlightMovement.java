package com.pla.herobrine_vessels.util;

import net.minecraft.world.phys.Vec3;

/** Camera-relative airborne steering; vertical lift remains controlled by Jump. */
public final class CapeFlightMovement {
    private CapeFlightMovement() {}

    public static Vec3 steer(Vec3 motion, float yaw, float strafe, float forward) {
        double magnitude = Math.sqrt(strafe * strafe + forward * forward);
        if (magnitude < 1.0E-5) return motion;
        double scale = .35 / Math.max(1, magnitude);
        double angle = Math.toRadians(yaw), sin = Math.sin(angle), cos = Math.cos(angle);
        double x = (strafe * cos - forward * sin) * scale;
        double z = (forward * cos + strafe * sin) * scale;
        // Limit acceleration rather than snapping sideways or giving diagonals a speed advantage.
        Vec3 correction = new Vec3(x - motion.x, 0, z - motion.z);
        if (correction.lengthSqr() > .08 * .08) correction = correction.normalize().scale(.08);
        return motion.add(correction);
    }
}
