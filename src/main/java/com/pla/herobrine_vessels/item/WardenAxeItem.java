package com.pla.herobrine_vessels.item;

import net.minecraft.world.item.Item;

import com.pla.annoyinglib.item.LegacySwordItem;

import com.pla.annoyinglib.item.LegacyTier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class WardenAxeItem extends LegacySwordItem {
    public WardenAxeItem() {
        super(new LegacyTier() {
            public int getUses() {
                return 1680;
            }

            public float getSpeed() {
                return 6.0F;
            }

            public float getAttackDamageBonus() {
                return 3.4F;
            }

            public int getLevel() {
                return 5;
            }

            public int getEnchantmentValue() {
                return 21;
            }

            public @NotNull Ingredient getRepairIngredient() {
                return Ingredient.of();
            }
        }, 3, -2.5F, (new Properties()));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemstack, Item.TooltipContext level, @NotNull List<Component> list, @NotNull TooltipFlag tooltipflag) {
        super.appendHoverText(itemstack, level, list, tooltipflag);
        list.add(Component.translatable("tooltip.herobrine_vessels.future_update"));
    }
}
