package com.pla.herobrine_vessels.item;

import com.pla.annoyinglib.util.ItemStackData;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class ShadowObsidianStraightItem extends Item {

    public ShadowObsidianStraightItem() {
        super((new Properties()).stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return ItemStackData.hasData(stack) && ItemStackData.read(stack).getBoolean("foil");
    }

    public boolean isCorrectToolForDrops(@NotNull BlockState blockstate) {
        return true;
    }
}
