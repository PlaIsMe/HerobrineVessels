package com.pla.herobrine_vessels.util;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** The three floating positions shared by Shadow Herobrine and the Ender Eye. */
public enum ShadowPillarFormation {
    TOP(0, 2),
    LEFT(-2, 0),
    RIGHT(2, 0);

    private final double lateral;
    private final double height;

    ShadowPillarFormation(double lateral, double height) {
        this.lateral = lateral;
        this.height = height;
    }

    public Vec3 position(LivingEntity owner, float partialTick) {
        float yaw = owner.getViewYRot(partialTick) * Mth.DEG_TO_RAD;
        return owner.getEyePosition(partialTick).add(-Mth.cos(yaw) * lateral, height, -Mth.sin(yaw) * lateral);
    }
}
