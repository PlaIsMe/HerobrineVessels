package com.pla.herobrine_vessels.util;

import com.pla.herobrine_vessels.config.AnnoyingVillagersConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class LowHerobrineCloneWeapons {
    private LowHerobrineCloneWeapons() {}

    public static Item pick(RandomSource random) {
        List<Item> weapons = new ArrayList<>();
        for (String itemId : AnnoyingVillagersConfig.LOW_HEROBRINE_CLONE_WEAPONS.get()) {
            ResourceLocation id = ResourceLocation.tryParse(itemId);
            if (id == null || !ForgeRegistries.ITEMS.containsKey(id)) continue;
            Item item = ForgeRegistries.ITEMS.getValue(id);
            if (item != null && item != Items.AIR) weapons.add(item);
        }
        if (weapons.isEmpty()) return random.nextBoolean() ? Items.DIAMOND_SWORD : Items.DIAMOND_AXE;
        return weapons.get(random.nextInt(weapons.size()));
    }
}
