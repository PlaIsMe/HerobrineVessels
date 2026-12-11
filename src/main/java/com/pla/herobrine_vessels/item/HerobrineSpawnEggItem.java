package com.pla.herobrine_vessels.item;


import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.world.RealmProgression;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public final class HerobrineSpawnEggItem extends DeferredSpawnEggItem {
    public HerobrineSpawnEggItem() {
        super(HerobrineVesselsModEntities.HEROBRINE, 0xFFFFFF, 0xFFFFFF, new Properties());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (blocked(context.getLevel(), context.getPlayer(), context.getItemInHand())) return InteractionResult.FAIL;
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (blocked(level, player, stack)) return InteractionResultHolder.fail(stack);
        return super.use(level, player, hand);
    }

    private boolean blocked(Level level, Player player, ItemStack stack) {
        if (!(level instanceof ServerLevel server) || getType(stack) != HerobrineVesselsModEntities.HEROBRINE.get()
                || RealmProgression.get(server.getServer()).canStartManualBattle()) return false;
        if (player != null) {
            player.displayClientMessage(Component.translatable("commands.herobrine_vessels.god_already_present"), true);
        }
        return true;
    }
}
