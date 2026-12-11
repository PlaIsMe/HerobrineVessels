package com.pla.herobrine_vessels.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface VoidCutCameraAccessor {
    @Invoker("setPosition")
    void vessels$setCutCameraPosition(Vec3 position);

    @Invoker("setRotation")
    void vessels$setCutCameraRotation(float yaw, float pitch, float roll);
}
