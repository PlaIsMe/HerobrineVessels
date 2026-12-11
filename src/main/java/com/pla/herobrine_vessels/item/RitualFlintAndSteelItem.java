package com.pla.herobrine_vessels.item;

import com.pla.herobrine_vessels.world.RealmProgression;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

public final class RitualFlintAndSteelItem extends FlintAndSteelItem {
    public RitualFlintAndSteelItem() {
        super(new Properties().durability(Items.FLINT_AND_STEEL.getDefaultInstance().getMaxDamage()));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() instanceof ServerPlayer player && !RealmProgression.inRealm(player)
                && RealmProgression.clickedShrine(context.getLevel(), context.getClickedPos(), context.getClickedFace()) != null
                && RealmProgression.get(player.server).isDefeated()) {
            InteractionResult result = super.useOn(context);
            if (result.consumesAction()) {
                // The shrine click skips client prediction, so send the usual ignition sound to its caster too.
                BlockPos ignition = context.getClickedPos().relative(context.getClickedFace());
                Vec3 center = Vec3.atCenterOf(ignition);
                var random = context.getLevel().getRandom();
                player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.FLINTANDSTEEL_USE),
                        SoundSource.BLOCKS, center.x, center.y, center.z, 1.0F, 0.8F + random.nextFloat() * 0.4F, random.nextLong()));
            }
            return result;
        }
        return super.useOn(context);
    }
}
