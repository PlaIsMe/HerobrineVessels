package com.pla.herobrine_vessels.loot;

import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RitualFlintAndSteelLootModifier extends LootModifier {
    private static final MapCodec<RitualFlintAndSteelLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).apply(instance, RitualFlintAndSteelLootModifier::new));
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> REGISTRY =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, HerobrineVessels.MOD_ID);

    static {
        REGISTRY.register("ritual_flint_and_steel", () -> CODEC);
    }

    private RitualFlintAndSteelLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        loot.add(new ItemStack(HerobrineVesselsModItems.RITUAL_FLINT_AND_STEEL.get()));
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
