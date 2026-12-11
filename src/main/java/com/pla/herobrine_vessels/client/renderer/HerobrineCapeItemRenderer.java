package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pla.herobrine_vessels.client.RealmCinematic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Inventory, held and dropped cape share the worn cape's pixel colors and cloth shape. */
public final class HerobrineCapeItemRenderer extends BlockEntityWithoutLevelRenderer {
    public HerobrineCapeItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(.5, 1, .5);
        var reward = context == ItemDisplayContext.GROUND ? RealmCinematic.featuredCape(stack) : null;
        if (reward != null) {
            // The item entity spins a paper-thin cape edge-on twice per turn.
            // Present its textured face to the camera for the reward close-up.
            var mc = Minecraft.getInstance();
            float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
            var towardViewer = mc.gameRenderer.getMainCamera().getPosition().subtract(reward.getPosition(partial));
            float angle = (float)Math.atan2(towardViewer.x, towardViewer.z);
            pose.mulPose(Axis.YP.rotation(angle - reward.getSpin(partial)));
            light = LightTexture.FULL_BRIGHT;
        }
        // Cloth coordinates run down from the shoulders. Keep the crimson outer face toward the GUI.
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        HerobrineCapeCloth.renderItem(pose, buffers, light, stack.hasFoil());
        pose.popPose();
    }
}
