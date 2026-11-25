package com.pla.herobrine_vessels.client;

import com.pla.annoyinglib.event.VanillaWeaponTooltipEvent;
import com.pla.annoyinglib.init.AnnoyingLibModKeyMappings;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.item.HerobrineCapeItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.List;

@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class CapeTooltip {
    @SubscribeEvent public static void tooltip(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        if (!(stack.getItem() instanceof HerobrineCapeItem)) return;
        var options = Minecraft.getInstance().options;
        List<Component> lines = event.getToolTip();
        line(lines, "flight", options.keyJump.getTranslatedKeyMessage());
        VanillaWeaponTooltipEvent.addCombatTooltip(lines, "tooltip.herobrine_vessels.cape.empty_hand");
        Component use = options.keyUse.getTranslatedKeyMessage();
        Component special = AnnoyingLibModKeyMappings.SPECIAL_ATTACK.getTranslatedKeyMessage();
        line(lines, "spikes", use);
        line(lines, "meteorite", use);
        line(lines, "stomp", special);
        line(lines, "black_hole", special);
        if (stack.getDamageValue() >= stack.getMaxDamage() - 1)
            lines.add(Component.translatable("tooltip.herobrine_vessels.cape.exhausted").withStyle(ChatFormatting.RED));
    }
    private static void line(List<Component> lines, String key, Object... args) {
        lines.add(Component.literal("  ").append(Component.translatable("tooltip.herobrine_vessels.cape." + key, args)).withStyle(ChatFormatting.GRAY));
    }
}
