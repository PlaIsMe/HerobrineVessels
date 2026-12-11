package com.pla.herobrine_vessels.util;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.ArrayList;
import java.util.List;

/** Keeps original collision below the cut. Sloped planes use conservative sixteenth-block steps. */
public final class VoidSlashCollision {
    private VoidSlashCollision() {}

    public static VoxelShape lower(VoxelShape original, Vec3 localOrigin, Vec3 normal) {
        double[] n = {normal.x, normal.y, normal.z};
        double plane = localOrigin.dot(normal);
        int axis = 0;
        for (int i = 1; i < 3; i++) if (Math.abs(n[i]) > Math.abs(n[axis])) axis = i;
        if (Math.abs(n[axis]) < 1.0E-8) return original;
        int u = (axis + 1) % 3, v = (axis + 2) % 3;
        boolean stepped = Math.abs(n[u]) > 1.0E-8 || Math.abs(n[v]) > 1.0E-8;
        List<AABB> boxes = new ArrayList<>();
        for (AABB box : original.toAabbs()) {
            double[] lo = {box.minX, box.minY, box.minZ}, hi = {box.maxX, box.maxY, box.maxZ};
            double min = 0, max = 0;
            for (int i = 0; i < 3; i++) {
                min += n[i] * (n[i] >= 0 ? lo[i] : hi[i]);
                max += n[i] * (n[i] >= 0 ? hi[i] : lo[i]);
            }
            if (min >= plane) continue;
            if (max <= plane) { boxes.add(box); continue; }
            int nu = Math.abs(n[u]) < 1.0E-8 ? 1 : Math.max(1, (int) Math.ceil((hi[u] - lo[u]) * 16));
            int nv = Math.abs(n[v]) < 1.0E-8 ? 1 : Math.max(1, (int) Math.ceil((hi[v] - lo[v]) * 16));
            for (int a = 0; a < nu; a++) for (int b = 0; b < nv; b++) {
                double[] low = lo.clone(), high = hi.clone();
                low[u] = lo[u] + (hi[u] - lo[u]) * a / nu;
                high[u] = lo[u] + (hi[u] - lo[u]) * (a + 1) / nu;
                low[v] = lo[v] + (hi[v] - lo[v]) * b / nv;
                high[v] = lo[v] + (hi[v] - lo[v]) * (b + 1) / nv;
                double other = n[u] * (n[u] >= 0 ? high[u] : low[u]) + n[v] * (n[v] >= 0 ? high[v] : low[v]);
                double edge = (plane - other) / n[axis];
                // Keep the clipped axis on the same grid as the other axes. Distinct irrational heights
                // otherwise expand the voxel coordinate grid on every union of an oblique cut.
                if (n[axis] > 0) high[axis] = Math.min(high[axis], stepped ? Math.floor(edge * 16) / 16 : edge);
                else low[axis] = Math.max(low[axis], stepped ? Math.ceil(edge * 16) / 16 : edge);
                if (high[axis] - low[axis] > 1.0E-7)
                    boxes.add(new AABB(low[0], low[1], low[2], high[0], high[1], high[2]));
            }
        }
        return union(boxes);
    }

    /** Balanced merges avoid rebuilding a growing compound shape for every incoming box, including saved legacy shapes. */
    public static VoxelShape union(List<AABB> boxes) { return merge(boxes, 0, boxes.size()).optimize(); }
    private static VoxelShape merge(List<AABB> boxes, int from, int to) {
        if (from == to) return Shapes.empty();
        if (to - from == 1) return Shapes.create(boxes.get(from));
        int middle = (from + to) >>> 1;
        return Shapes.joinUnoptimized(merge(boxes, from, middle), merge(boxes, middle, to), BooleanOp.OR);
    }
}
