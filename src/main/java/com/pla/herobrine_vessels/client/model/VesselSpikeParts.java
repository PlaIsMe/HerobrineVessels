package com.pla.herobrine_vessels.client.model;

import net.minecraft.client.model.geom.ModelPart;

/** Remaps the spike export's atlas faces to the existing 16x16 block materials. */
public final class VesselSpikeParts {
    private VesselSpikeParts() {}

    // Keep the export's constructor signature so geometry and animation data remain untouched.
    public static ModelPart.Cube cube(float x, float y, float z, float sx, float sy, float sz,
                                      float inflate, float atlasWidth, float atlasHeight, float[][] atlasUv) {
        float[][] faces = new float[6][];
        for (int face = 0; face < faces.length; face++)
            if (atlasUv[face] != null) faces[face] = new float[]{0, 0, 16, 16};
        return VesselModelParts.cube(x, y, z, sx, sy, sz, inflate, 16, 16, faces);
    }
}
