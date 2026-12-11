package com.pla.herobrine_vessels.client.engine;

import com.pla.herobrine_vessels.client.renderer.VoidRenderTypes;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import static com.pla.herobrine_vessels.client.engine.VoidCutMesh.*;

/** Closes each independent horizontal silhouette, keeping disconnected limbs separate. */
public final class VoidMobMesh {
    private VoidMobMesh() {}
    private record Key(long x, long z) {
        static Key of(Vec3 p) { return new Key(Math.round(p.x * 10000), Math.round(p.z * 10000)); }
    }
    private record Edge(Key a, Key b) {}

    public static Mesh cut(List<Face> original) {
        List<Face> top = new ArrayList<>(), bottom = new ArrayList<>();
        Map<Key, Vec3> points = new LinkedHashMap<>();
        Map<Key, Set<Key>> links = new LinkedHashMap<>();
        Vec3 normal = new Vec3(0, 1, 0);
        for (Face face : original) {
            split(face.type(), face.vertices(), normal, top, bottom);
            List<Vec3> crossings = new ArrayList<>(2);
            var polygon = face.vertices();
            for (int i = 0; i < polygon.size(); i++) {
                Vec3 a = polygon.get(i).point(), b = polygon.get((i + 1) % polygon.size()).point();
                if ((a.y < 0) == (b.y < 0)) continue;
                Vec3 cross = a.lerp(b, a.y / (a.y - b.y));
                if (crossings.stream().noneMatch(p -> p.distanceToSqr(cross) < 1.0E-10)) crossings.add(cross);
            }
            if (crossings.size() != 2) continue;
            Key a = Key.of(crossings.get(0)), b = Key.of(crossings.get(1));
            if (a.equals(b)) continue;
            points.putIfAbsent(a, crossings.get(0)); points.putIfAbsent(b, crossings.get(1));
            links.computeIfAbsent(a, k -> new LinkedHashSet<>()).add(b);
            links.computeIfAbsent(b, k -> new LinkedHashSet<>()).add(a);
        }
        Set<Edge> used = new HashSet<>();
        for (var entry : links.entrySet()) for (Key next : entry.getValue()) {
            Key first = entry.getKey();
            if (used.contains(new Edge(first, next))) continue;
            List<Vec3> loop = new ArrayList<>();
            loop.add(points.get(first));
            Key previous = first, current = next;
            for (int count = 0; count <= points.size(); count++) {
                used.add(new Edge(previous, current)); used.add(new Edge(current, previous));
                if (current.equals(first)) { cap(loop, top, bottom); break; }
                loop.add(points.get(current));
                Key following = null;
                for (Key candidate : links.getOrDefault(current, Set.of())) {
                    if (!candidate.equals(previous) && !used.contains(new Edge(current, candidate))) { following = candidate; break; }
                }
                if (following == null) break;
                previous = current; current = following;
            }
        }
        return new Mesh(top, bottom);
    }

    private static void cap(List<Vec3> loop, List<Face> top, List<Face> bottom) {
        if (loop.size() < 3) return;
        double area = 0;
        for (int i = 0; i < loop.size(); i++) {
            Vec3 a = loop.get(i), b = loop.get((i + 1) % loop.size());
            area += a.x * b.z - b.x * a.z;
        }
        if (Math.abs(area) < 1.0E-10) return;
        List<Vec3> remaining = new ArrayList<>(loop);
        if (area < 0) Collections.reverse(remaining);
        // Ear clipping preserves concave silhouettes instead of filling the space between limbs.
        int attempts = remaining.size() * remaining.size();
        while (remaining.size() >= 3 && attempts-- > 0) {
            boolean clipped = false;
            for (int i = 0; i < remaining.size(); i++) {
                Vec3 a = remaining.get((i + remaining.size() - 1) % remaining.size()), b = remaining.get(i), c = remaining.get((i + 1) % remaining.size());
                if (cross(a, b, c) <= 1.0E-10) continue;
                boolean contains = false;
                for (Vec3 p : remaining) {
                    if (p == a || p == b || p == c) continue;
                    if (cross(a, b, p) > 1.0E-9 && cross(b, c, p) > 1.0E-9 && cross(c, a, p) > 1.0E-9) { contains = true; break; }
                }
                if (contains) continue;
                top.add(new Face(VoidRenderTypes.CUT, List.of(vertex(a, -1), vertex(b, -1), vertex(c, -1))));
                bottom.add(new Face(VoidRenderTypes.CUT, List.of(vertex(c, 1), vertex(b, 1), vertex(a, 1))));
                remaining.remove(i); clipped = true; break;
            }
            if (!clipped) break;
        }
    }
    private static double cross(Vec3 a, Vec3 b, Vec3 c) { return (b.x - a.x) * (c.z - a.z) - (b.z - a.z) * (c.x - a.x); }
    private static Vertex vertex(Vec3 p, int sign) { return new Vertex(p, (float) p.x, (float) p.z, 1, 1, 1, 1, new Vec3(0, sign, 0), 15728880); }
}
