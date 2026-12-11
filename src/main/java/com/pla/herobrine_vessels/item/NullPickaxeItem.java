package com.pla.herobrine_vessels.item;

import net.minecraft.world.item.Item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class NullPickaxeItem extends PickaxeItem {

    public NullPickaxeItem() {
        super(Tiers.DIAMOND, new Item.Properties().attributes(createAttributes(Tiers.DIAMOND, 1, -2.8F)));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemstack, Item.TooltipContext level, @NotNull List<Component> list, @NotNull TooltipFlag tooltipflag) {
        super.appendHoverText(itemstack, level, list, tooltipflag);
        list.add(Component.translatable("tooltip.herobrine_vessels.null_weapon"));
    }
}
