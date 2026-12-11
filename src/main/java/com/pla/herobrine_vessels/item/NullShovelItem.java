package com.pla.herobrine_vessels.item;

import net.minecraft.world.item.Item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class NullShovelItem extends ShovelItem {

    public NullShovelItem() {
        super(Tiers.DIAMOND, new Item.Properties().attributes(createAttributes(Tiers.DIAMOND, 1.5F, -3.0F)));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemstack, Item.TooltipContext level, @NotNull List<Component> list, @NotNull TooltipFlag tooltipflag) {
        super.appendHoverText(itemstack, level, list, tooltipflag);
        list.add(Component.translatable("tooltip.herobrine_vessels.null_weapon"));
    }
}
