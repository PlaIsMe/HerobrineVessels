package com.pla.herobrine_vessels.item;

import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class RitualFlintAndSteelItem extends FlintAndSteelItem {
    public RitualFlintAndSteelItem() {
        super(new Properties().durability(Items.FLINT_AND_STEEL.getMaxDamage()));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
