package com.pla.herobrine_vessels.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Native ModelPart construction with exact per-face Blockbench UVs. */
public final class VesselModelParts {
    private VesselModelParts() {}

    public static ModelPart part(float x, float y, float z, float rx, float ry, float rz,
                                 List<ModelPart.Cube> cubes, Map<String, ModelPart> children) {
        ModelPart part = new ModelPart(cubes, children);
        PartPose pose = PartPose.offsetAndRotation(x, y, z, rx, ry, rz);
        part.setInitialPose(pose); part.loadPose(pose);
        return part;
    }

    public static ModelPart.Cube cube(float x, float y, float z, float sx, float sy, float sz,
                                      float inflate, float width, float height, float[][] uv) {
        return new FaceCube(x, y, z, sx, sy, sz, inflate, width, height, uv);
    }

    // Vanilla CubeListBuilder uses box UVs. These authored cubes also contain independent,
    // fractional and reversed face rectangles, which must survive the Java export unchanged.
    private static final class FaceCube extends ModelPart.Cube {
        private static final int[][] CORNERS = {{1,0,3,2},{4,5,6,7},{0,4,7,3},{5,1,2,6},{3,7,6,2},{0,1,5,4}};
        private final Vector3f[] points;
        private final float[][] uv;
        private final float width, height;

        FaceCube(float x,float y,float z,float sx,float sy,float sz,float inflate,float width,float height,float[][] uv) {
            super(0,0,x,y,z,sx,sy,sz,inflate,inflate,inflate,false,width,height,Set.of());
            float ax=(x-inflate)/16, ay=(y-inflate)/16, az=(z-inflate)/16;
            float bx=(x+sx+inflate)/16, by=(y+sy+inflate)/16, bz=(z+sz+inflate)/16;
            points = new Vector3f[]{new Vector3f(ax,ay,az),new Vector3f(bx,ay,az),new Vector3f(bx,by,az),new Vector3f(ax,by,az),
                    new Vector3f(ax,ay,bz),new Vector3f(bx,ay,bz),new Vector3f(bx,by,bz),new Vector3f(ax,by,bz)};
            this.width=width; this.height=height; this.uv=uv;
        }

        @Override public void compile(PoseStack.Pose pose, VertexConsumer out, int light, int overlay,
                                       float red, float green, float blue, float alpha) {
            Vector3f[] transformed = new Vector3f[8];
            for(int i=0;i<8;i++) transformed[i]=pose.pose().transformPosition(new Vector3f(points[i]));
            for(int side=0;side<6;side++) {
                if(uv[side]==null) continue;
                int[] ids=CORNERS[side]; float[] face=uv[side];
                Vector3f normal=new Vector3f(transformed[ids[1]]).sub(transformed[ids[0]])
                        .cross(new Vector3f(transformed[ids[2]]).sub(transformed[ids[0]]));
                if(normal.lengthSquared()<1e-12) continue;
                normal.normalize();
                for(int i=0;i<4;i++) {
                    Vector3f p=transformed[ids[i]];
                    out.vertex(p.x,p.y,p.z).color(red,green,blue,alpha)
                            .uv((face[0]+(i==0||i==3?0:face[2]))/width,(face[1]+(i<2?face[3]:0))/height)
                            .overlayCoords(overlay).uv2(light).normal(normal.x,normal.y,normal.z).endVertex();
                }
            }
        }
    }
}
