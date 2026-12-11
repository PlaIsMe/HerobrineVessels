package com.pla.herobrine_vessels.item;

import com.pla.herobrine_vessels.client.renderer.HerobrineCapeItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A repairable chest-slot relic. At one durability it becomes dormant, like Elytra. */
public final class HerobrineCapeItem extends Item implements Equipable {
    public static final int REVEAL_TICKS = 60;
    private static final String REVEAL = "HerobrineCapeReveal";

    public static void beginReveal(ItemEntity reward) {
        reward.setExtendedLifetime();
        reward.setInvulnerable(true);
        reward.setPickUpDelay(REVEAL_TICKS);
        reward.setNoGravity(true);
        reward.setDeltaMovement(Vec3.ZERO);
        reward.getPersistentData().putInt(REVEAL, REVEAL_TICKS);
    }

    @Override public boolean onEntityItemUpdate(ItemStack stack, ItemEntity reward) {
        var data = reward.getPersistentData();
        if (reward.level().isClientSide || !data.contains(REVEAL)) return false;
        int remaining = data.getInt(REVEAL);
        if (remaining > 0) {
            data.putInt(REVEAL, remaining - 1);
            reward.setDeltaMovement(Vec3.ZERO);
        } else if (reward.onGround() || reward.isInWater() || reward.isInLava()) {
            reward.setNoGravity(false);
            data.remove(REVEAL);
        } else {
            reward.setDeltaMovement(0, -.065, 0);
            reward.hasImpulse = true;
        }
        return false;
    }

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
