package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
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
        // Cloth coordinates run down from the shoulders. Keep the crimson outer face toward the GUI.
        pose.translate(.5, 1, .5);
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        HerobrineCapeCloth.renderItem(pose, buffers, light, stack.hasFoil());
        pose.popPose();
    }
}
