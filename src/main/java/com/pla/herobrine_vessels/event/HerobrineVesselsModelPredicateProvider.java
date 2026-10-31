package com.pla.herobrine_vessels.event;

import com.pla.annoyinglib.event.ModModelPredicateProvider.Pre;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.item.EnderAegisItem;
import com.pla.herobrine_vessels.item.ShadowObsidianPillarItem;
import com.pla.herobrine_vessels.item.ShadowObsidianSwordItem;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = HerobrineVessels.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class HerobrineVesselsModelPredicateProvider {
    // Match the namespace retained by the migrated item model overrides and textures.
    public static final String RESOURCE_NAMESPACE = HerobrineVessels.MOD_ID;
    public static final Material LOCATION_ENDER_AEGIS = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.fromNamespaceAndPath(RESOURCE_NAMESPACE, "item/ender_aegis"));

    @SubscribeEvent
    public static void init(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            addShieldPropertyOverrides(ResourceLocation.fromNamespaceAndPath(RESOURCE_NAMESPACE,"blocking"),(stack,world,entity,seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F,HerobrineVesselsModItems.ENDER_AEGIS.get());
            addShieldPropertyOverrides(ResourceLocation.fromNamespaceAndPath(RESOURCE_NAMESPACE,"second_form"),(stack,world,entity,seed) -> EnderAegisItem.isSecondForm(stack) ? 1.0F : 0.0F,HerobrineVesselsModItems.ENDER_AEGIS.get());
            if (VanillaWeaponAbilityUtil.abilitiesEnabled()) ItemProperties.register(HerobrineVesselsModItems.SHADOW_OBSIDIAN_PILLAR.get(), ResourceLocation.fromNamespaceAndPath(RESOURCE_NAMESPACE, "burst"), (stack, world, entity, seed) -> ShadowObsidianPillarItem.isBurst(stack) ? 1.0F : 0.0F);
            if (VanillaWeaponAbilityUtil.abilitiesEnabled()) ItemProperties.register(HerobrineVesselsModItems.SHADOW_OBSIDIAN_SWORD.get(), ResourceLocation.fromNamespaceAndPath(RESOURCE_NAMESPACE, "straight_form"), (stack, world, entity, seed) -> ShadowObsidianSwordItem.isStraightForm(stack) ? 1.0F : 0.0F);
        });
    }

    private static void addShieldPropertyOverrides(ResourceLocation override, ClampedItemPropertyFunction propertyGetter, ItemLike... shields) {
        for (ItemLike shield : shields) {
            ItemProperties.register(shield.asItem(), override, propertyGetter);
        }
    }

    @SuppressWarnings("deprecation")
    @SubscribeEvent
    public static void onStitch(Pre event) {
        if (event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
            event.addSprite(LOCATION_ENDER_AEGIS.texture());
        }
    }
}
