package com.pla.herobrine_vessels.client.renderer;

/** Deterministic angular discharge in local coordinates: Y runs from mouth to collision. */
public final class DragonThunderGeometry {
    @FunctionalInterface
    public interface VertexSink {
        void vertex(float x, float y, float z, float red, float green, float blue, float alpha);
    }

    private DragonThunderGeometry() {}

    public static void emit(VertexSink sink, float length, float age, int seed) {
        if (!Float.isFinite(length) || length < .01F) return;
        int steps = Math.max(8, Math.min(64, (int) Math.ceil(length / 1.5F)));
        int frame = (int) Math.floor(age / 2);
        float spread = Math.min(1.4F, length * .025F);
        float[] xs = new float[steps + 1], zs = new float[steps + 1];
        for (int i = 1; i < steps; i++) {
            float taper = (float) Math.sin(Math.PI * i / steps);
            xs[i] = noise(seed, frame, i) * spread * taper;
            zs[i] = noise(seed + 37, frame, i) * spread * taper;
        }
        float pulse = .85F + .15F * (float) Math.sin(age * 1.7 + seed);
        for (int layer = 0; layer < 3; layer++) {
            float width = (layer == 0 ? .45F : layer == 1 ? .15F : .065F) * pulse;
            float g = layer == 2 ? .94F : .18F, b = layer == 2 ? 1 : .9F;
            float alpha = layer == 0 ? .13F : layer == 1 ? .65F : .98F;
            for (int i = 0; i < steps; i++)
                strip(sink, xs[i], length * i / steps, zs[i], xs[i + 1], length * (i + 1) / steps, zs[i + 1], width, 1, g, b, alpha);
        }
        // Short jagged forks peel away and fade at their tips.
        for (int branch = 0; branch < 4; branch++) {
            int start = 1 + Math.floorMod(seed + frame + branch * 13, Math.max(1, steps - 4));
            int finish = Math.min(steps, start + 3);
            float direction = noise(seed + branch, frame, 71) < 0 ? -1 : 1;
            float ax = xs[start], ay = length * start / steps, az = zs[start];
            for (int j = 1; j <= 4; j++) {
                float t = j / 4F;
                float bx = xs[start] + (xs[finish] - xs[start]) * t + direction * spread * t * 1.6F
                        + noise(seed + branch * 17, frame, j) * spread * .25F;
                float by = length * (start + (finish - start) * t) / steps;
                float bz = zs[start] + (zs[finish] - zs[start]) * t;
                float fade = 1 - t * .75F;
                strip(sink, ax, ay, az, bx, by, bz, .09F * fade, 1, .15F, .85F, .25F * fade);
                strip(sink, ax, ay, az, bx, by, bz, .035F * fade, 1, .8F, 1, .8F * fade);
                ax = bx; ay = by; az = bz;
            }
        }
    }

    private static float noise(int seed, int frame, int index) {
        int n = seed * 73428767 ^ frame * 912931 ^ index * 19349663;
        n ^= n >>> 13;
        n *= 1274126177;
        return ((n >>> 8) & 65535) / 32767.5F - 1;
    }

    private static void strip(VertexSink sink, float ax, float ay, float az, float bx, float by, float bz,
                              float width, float r, float g, float b, float alpha) {
        sink.vertex(ax - width, ay, az, r, g, b, alpha);
        sink.vertex(bx - width, by, bz, r, g, b, alpha);
        sink.vertex(bx + width, by, bz, r, g, b, alpha);
        sink.vertex(ax + width, ay, az, r, g, b, alpha);
    }
}
