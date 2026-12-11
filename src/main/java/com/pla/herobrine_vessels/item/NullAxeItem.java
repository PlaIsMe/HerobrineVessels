package com.pla.herobrine_vessels.item;

import net.minecraft.world.item.Item;

import com.pla.annoyinglib.rig.RigCombatProfileProvider;
import com.pla.annoyinglib.rig.RigCombatStyle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class NullAxeItem extends AxeItem implements RigCombatProfileProvider {

    public NullAxeItem() {
        super(Tiers.DIAMOND, new Item.Properties().attributes(createAttributes(Tiers.DIAMOND, 5.0F, -3.0F)));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemstack, Item.TooltipContext level, @NotNull List<Component> list, @NotNull TooltipFlag tooltipflag) {
        super.appendHoverText(itemstack, level, list, tooltipflag);
        list.add(Component.translatable("tooltip.herobrine_vessels.null_weapon"));
    }

    @Override
    public RigCombatStyle getRigCombatStyle(ItemStack stack) {
        return RigCombatStyle.AXE;
    }
}
