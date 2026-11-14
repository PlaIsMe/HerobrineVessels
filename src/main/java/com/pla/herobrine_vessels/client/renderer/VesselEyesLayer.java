package com.pla.herobrine_vessels.client.renderer;

import com.pla.annoyinglib.client.model.ModelRig;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** The existing white eye mask remains visible even against the realm's dark sky. */
public final class VesselEyesLayer<T extends Mob> extends EyesLayer<T, ModelRig<T>> {
    private static final RenderType EYES = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(
            "herobrine_vessels", "textures/entities/elite_herobrine_eye.png"));
    public VesselEyesLayer(RenderLayerParent<T, ModelRig<T>> parent) { super(parent); }
    @Override public RenderType renderType() { return EYES; }
}
