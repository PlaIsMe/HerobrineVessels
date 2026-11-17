package com.pla.herobrine_vessels.item;

import com.pla.herobrine_vessels.client.renderer.HerobrineCapeItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** A repairable chest-slot relic. At one durability it becomes dormant, like Elytra. */
public final class HerobrineCapeItem extends Item implements Equipable {
    public HerobrineCapeItem() { super(new Properties().durability(1728).rarity(Rarity.EPIC).fireResistant()); }
    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private HerobrineCapeItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new HerobrineCapeItemRenderer();
                return renderer;
            }
        });
    }
    @Override public EquipmentSlot getEquipmentSlot(ItemStack stack) { return EquipmentSlot.CHEST; }
    @Override public EquipmentSlot getEquipmentSlot() { return EquipmentSlot.CHEST; }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }
    @Override public boolean isValidRepairItem(ItemStack stack, ItemStack material) { return false; }
    @Override public int getEnchantmentValue() { return 1; }
}
