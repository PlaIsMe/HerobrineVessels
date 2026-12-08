package com.pla.herobrine_vessels.util;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Shared hand-to-target light sampling for real helpers and the render-only spirit stage. */
public final class HerobrineAssistanceLight {
    private HerobrineAssistanceLight() {}
    @FunctionalInterface public interface Emitter { void emit(Vec3 position, Vec3 velocity); }

    public static void emit(Vec3 from, Vec3 end, int tick, RandomSource random, Emitter emitter) {
        Vec3 d = end.subtract(from);
        double length = d.length();
        if (length <= 1.0e-4) return;
        Vec3 direction = d.scale(1 / length);
        Vec3 u = direction.cross(Math.abs(direction.y) < .99 ? new Vec3(0,1,0) : new Vec3(1,0,0)).normalize();
        Vec3 v = direction.cross(u).normalize();
        int steps = Mth.clamp((int)(length * 6), 6, 72);
        for (int i = (tick >> 1) % 4; i <= steps; i += 4) {
            if (random.nextFloat() < .70F) continue;
            double t = i / (double)steps;
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = (.05 + .20 * t) * Math.sqrt(random.nextDouble());
            Vec3 offset = u.scale(Math.cos(angle) * radius).add(v.scale(Math.sin(angle) * radius));
            emitter.emit(from.add(d.scale(t)).add(offset), direction.scale(.02).add(offset.scale(.10)));
        }
    }
}
