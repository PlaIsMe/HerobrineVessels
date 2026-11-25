package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.engine.DragonThunderImpactVfx;
import com.pla.herobrine_vessels.entity.DragonThunderEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class DragonThunderRenderer extends EntityRenderer<DragonThunderEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/dragon_thunder.png");

    public DragonThunderRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override
    public void render(@NotNull DragonThunderEntity thunder, float yaw, float partial, @NotNull PoseStack pose,
                       @NotNull MultiBufferSource buffers, int light) {
        int castAge = thunder.getCastAge();
        if (castAge == 0) return;
        Vec3 origin = new Vec3(Mth.lerp(partial, thunder.xOld, thunder.getX()),
                Mth.lerp(partial, thunder.yOld, thunder.getY()), Mth.lerp(partial, thunder.zOld, thunder.getZ()));
        Vec3 mouth = thunder.caster == null ? origin : thunder.caster.thunderMouthPos(partial);
        Vec3 offset = mouth.subtract(origin);
        float age = castAge + partial;
        pose.pushPose();
        pose.translate(offset.x, offset.y, offset.z);
        DragonThunderImpactVfx.mouth(pose, buffers, Vec3.ZERO, age, entityRenderDispatcher.cameraOrientation());
        if (castAge >= DragonThunderEntity.STRIKE_START) {
            Vec3 direction = thunder.getStrikeEnd().subtract(mouth);
            float length = (float) direction.length();
            if (length > .01F) {
                Vec3 along = direction.normalize();
                Vec3 across = along.cross(entityRenderDispatcher.camera.getPosition().subtract(mouth)).normalize();
                if (across.lengthSqr() < .001) across = along.cross(new Vec3(0, 1, 0)).normalize();
                if (across.lengthSqr() < .001) across = new Vec3(1, 0, 0);
                Vec3 side = across, depth = along.cross(side).normalize();
                var matrix = pose.last().pose();
                var out = buffers.getBuffer(DragonThunderRenderType.BOLT);
                DragonThunderGeometry.emit((x, y, z, r, g, b, a) -> out.vertex(matrix,
                        (float) (side.x * x + along.x * y + depth.x * z),
                        (float) (side.y * x + along.y * y + depth.y * z),
                        (float) (side.z * x + along.z * y + depth.z * z)).color(r, g, b, a).endVertex(), length, age, thunder.getId());
            }
        }
        pose.popPose();
    }

    @Override public @NotNull ResourceLocation getTextureLocation(@NotNull DragonThunderEntity entity) { return TEXTURE; }
}
