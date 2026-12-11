package com.pla.herobrine_vessels.client.renderer;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pla.herobrine_vessels.entity.PortalEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.bus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public class PortalEntityRenderer extends EntityRenderer<PortalEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/portal.png");

    public PortalEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
            @NotNull PortalEntity portal,
            float entityYaw,
            float partialTicks,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource buffer,
            int packedLight
    ) {
        // Geometry is emitted once in the post-world pass, where shaderpacks cannot
        // replace the portal program or suppress its color writes.
        super.render(portal, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @SubscribeEvent public static void renderPortals(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var buffers = mc.renderBuffers().bufferSource();
        try (var pass = new WorldVfxPass(event)) {
            for (var entity : mc.level.entitiesForRendering()) {
                if (!(entity instanceof PortalEntity portal) || portal.isInvisible()
                        || !portal.shouldRenderAtSqrDistance(portal.distanceToSqr(event.getCamera().getPosition()))
                        || !event.getFrustum().isVisible(portal.getBoundingBox().inflate(2))) continue;
                PoseStack pose = pass.pose;
                pose.pushPose();
                Vec3 offset = portal.getPosition(event.getPartialTick().getGameTimeDeltaPartialTick(false)).subtract(event.getCamera().getPosition());
                pose.translate(offset.x, offset.y, offset.z);
                drawPortal(portal, event.getPartialTick().getGameTimeDeltaPartialTick(false), pose, buffers);
                pose.popPose();
            }
            buffers.endBatch(PortalGlow.LIGHT);
        }
    }

    private static void drawPortal(PortalEntity portal, float partialTicks, PoseStack poseStack, MultiBufferSource buffer) {

        poseStack.pushPose();

        float yaw = Mth.lerp(partialTicks, portal.yRotO, portal.getYRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));

        float age = portal.tickCount + partialTicks;
        float growth = Mth.clamp(age / 8F, 0, 1);
        float fade = portal.isRealmExit() ? 1F : Mth.clamp((PortalEntity.LIFETIME_TICKS - age) / 12F, 0, 1);
        poseStack.translate(0, PortalEntity.HEIGHT * .5F, 0);
        PortalGlow.draw(poseStack, buffer, PortalEntity.WIDTH * .5F * growth, age, fade);

        poseStack.popPose();
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull PortalEntity portal) {
        return TEXTURE;
    }
}
