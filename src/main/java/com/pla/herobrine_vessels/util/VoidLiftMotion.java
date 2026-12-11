package com.pla.herobrine_vessels.util;

import net.minecraft.util.Mth;

/** Shared ballistic clock: upward impulse, diminishing levitation, then accelerated descent to the cut plane. */
public final class VoidLiftMotion {
    public static final int RELEASE = 40, FALL_TICKS = 8, DURATION = RELEASE + FALL_TICKS;
    private VoidLiftMotion() {}

    public static float height(float age, float peak) {
        float t = Math.max(0, age);
        if (t < 10) return peak * (0.16F * t - 0.008F * t * t);
        if (t < RELEASE) {
            float drift = (t - 10) / (RELEASE - 10);
            return peak * (0.8F + 0.2F * (1 - (1 - drift) * (1 - drift)));
        }
        float falling = Mth.clamp((t - RELEASE) / FALL_TICKS, 0, 1);
        return peak * (1 - falling * falling);
    }

    public static float roll(float age, float angle) {
        float rise = Mth.clamp(age / 8, 0, 1);
        float fall = Mth.clamp((age - RELEASE) / FALL_TICKS, 0, 1);
        return angle * rise * (1 - fall * fall * (3 - 2 * fall));
    }
}
