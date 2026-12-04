package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.annoyinglib.client.cape.CapeType;
import com.pla.annoyinglib.client.cape.PhysicsCapeRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Herobrine material and profile; the reusable layer and simulation belong to AnnoyingLib. */
public final class HerobrineCapeCloth {
    public static final CapeType TYPE = new CapeType(10,16,.625,1,5.5,.035,.85);
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "herobrine_vessels","textures/cape/herobrine_god.png");
    public static final Vec3 ATTACHMENT = new Vec3(0,.035,.16);

    private HerobrineCapeCloth() {}

    /** Inventory items use the same material and dimensions, without retaining a simulation. */
    public static void renderItem(PoseStack pose, MultiBufferSource buffers, int light, boolean foil) {
        PhysicsCapeRenderer.renderRest(pose,buffers,light,foil,TYPE,TEXTURE);
    }
}
