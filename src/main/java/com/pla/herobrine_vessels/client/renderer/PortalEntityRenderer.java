package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pla.herobrine_vessels.entity.PortalEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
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

        poseStack.pushPose();

        float yaw = Mth.lerp(partialTicks, portal.yRotO, portal.getYRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));

        float age = portal.tickCount + partialTicks;
        float growth = Mth.clamp(age / 8F, 0, 1);
        float fade = portal.isRealmExit() ? 1F : Mth.clamp((PortalEntity.LIFETIME_TICKS - age) / 12F, 0, 1);
        poseStack.translate(0, PortalEntity.HEIGHT * .5F, 0);
        PortalGlow.draw(poseStack, buffer, PortalEntity.WIDTH * .5F * growth, age, fade);

        poseStack.popPose();
        super.render(portal, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull PortalEntity portal) {
        return TEXTURE;
    }
}
