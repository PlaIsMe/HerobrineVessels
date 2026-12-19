package com.pla.herobrine_vessels.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

/** Blockbench Java models animated by Minecraft's native keyframe player. */
public final class VesselAnimationModel extends HierarchicalModel<Entity> {
    private final ModelPart root;
    private final AnimationDefinition animation;
    private final Vector3f scratch = new Vector3f();

    public VesselAnimationModel(ModelPart root, AnimationDefinition animation) {
        this.root=root; this.animation=animation;
    }
    @Override public ModelPart root() { return root; }
    @Override public void setupAnim(Entity entity,float limbSwing,float limbSwingAmount,float age,float yaw,float pitch) {
        pose(age/20);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vertices, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        // The fast model renderer reads vanilla cube faces directly. These cubes emit their own UV-mapped faces.
        root.visit(pose, (transform, path, index, cube) ->
                cube.compile(transform, vertices, light, overlay, red, green, blue, alpha));
    }

    public void pose(float seconds) {
        root.getAllParts().forEach(ModelPart::resetPose);
        KeyframeAnimations.animate(this, animation, Math.round(Math.max(0,seconds)*1000), 1, scratch);
    }
    public Vector3f samplePoint(float seconds, String[] path, Vector3f localPixels) {
        pose(seconds);
        PoseStack stack=new PoseStack();
        ModelPart current=root; current.translateAndRotate(stack);
        for(String name:path) { current=current.getChild(name); current.translateAndRotate(stack); }
        return stack.last().pose().transformPosition(new Vector3f(localPixels).div(16));
    }
}
