package com.pla.herobrine_vessels;

import com.pla.herobrine_vessels.event.LegacyProjectileRegistryMigration;

import com.pla.annoyinglib.util.ItemStackData;

import net.neoforged.fml.common.EventBusSubscriber;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;

import com.pla.herobrine_vessels.event.HerobrineVesselsModelPredicateProvider;
import com.pla.herobrine_vessels.loot.RitualFlintAndSteelLootModifier;
import net.minecraft.client.renderer.item.ItemProperties;
import com.pla.herobrine_vessels.network.*;
import com.pla.herobrine_vessels.init.*;
import com.pla.herobrine_vessels.config.*;
import net.neoforged.fml.config.ModConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(HerobrineVessels.MOD_ID)
public class HerobrineVessels
{
    public static final String MOD_ID = "herobrine_vessels";
    public static final Logger LOGGER = LogUtils.getLogger();

    public HerobrineVessels(IEventBus modEventBus, ModContainer context) {
        modEventBus.addListener(this::registerPayloads);
        LegacyProjectileRegistryMigration.register();
        modEventBus.addListener(this::commonSetup);
        com.pla.annoyinglib.world.AVWorldSpawns.registerSource(MOD_ID, builder -> {
            for (HerobrineVesselsSpawnConfig.Entry entry : HerobrineVesselsSpawnConfig.ENTRIES) {
                var spawn = HerobrineVesselsSpawnConfig.getSpawnConfig(entry.entityId());
                com.pla.annoyinglib.world.AVWorldSpawns.addSpawn(builder, ResourceLocation.fromNamespaceAndPath(MOD_ID, entry.entityId()), spawn.weight(), spawn.minCount(), spawn.maxCount());
            }
        });
        HerobrineVesselsModEntities.REGISTRY.register(modEventBus);
        HerobrineVesselsModItems.REGISTRY.register(modEventBus);
        RitualFlintAndSteelLootModifier.REGISTRY.register(modEventBus);
        HerobrineVesselsModBlocks.REGISTRY.register(modEventBus);
        HerobrineVesselsModBlockEntities.REGISTRY.register(modEventBus);
        HerobrineVesselsModMobEffects.REGISTRY.register(modEventBus);
        HerobrineVesselsModMobEffects.GROUND_STUCK_REGISTRY.register(modEventBus);
        HerobrineVesselsModParticleTypes.REGISTRY.register(modEventBus);
        HerobrineVesselsModSounds.register(modEventBus);
        HerobrineVesselsModCreativeTabs.register(modEventBus);
        HerobrineVesselsModCapabilities.REGISTRY.register(modEventBus);
        context.registerConfig(ModConfig.Type.COMMON, HerobrineVesselsConfig.SPEC, "herobrine_vessels-common.toml");
        context.registerConfig(ModConfig.Type.COMMON, HerobrineVesselsSpawnConfig.SPEC, "herobrine_vessels-spawns.toml");
        context.registerConfig(ModConfig.Type.CLIENT, HerobrineVesselsClientConfig.SPEC, "herobrine_vessels-client.toml");
        if (FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(this::clientSetup);
        }
    }

    private void clientSetup(final FMLClientSetupEvent event) {

    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(com.pla.herobrine_vessels.spawnhandler.HerobrineWorldEvents::register);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }


    @EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                ItemProperties.register(
                        HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER.get(),
                        ResourceLocation.fromNamespaceAndPath(HerobrineVesselsModelPredicateProvider.RESOURCE_NAMESPACE, "second_form"),
                        (stack, level, entity, seed) -> {
                            if (ItemStackData.hasData(stack) && ItemStackData.read(stack).getBoolean("SecondForm")) {
                                return 1.0F;
                            }
                            return 0.0F;
                        }
                );
                ItemProperties.register(
                        HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER.get(),
                        ResourceLocation.fromNamespaceAndPath(HerobrineVesselsModelPredicateProvider.RESOURCE_NAMESPACE, "snake_animation"),
                        (stack, level, entity, seed) -> {
                            if (ItemStackData.hasData(stack) && ItemStackData.read(stack).getBoolean("SnakeAnimation")) {
                                return 1.0F;
                            }
                            return 0.0F;
                        }
                );
                ItemProperties.register(
                        HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER.get(),
                        ResourceLocation.fromNamespaceAndPath(HerobrineVesselsModelPredicateProvider.RESOURCE_NAMESPACE, "snake_animation_ready"),
                        (stack, level, entity, seed) -> {
                            if (ItemStackData.hasData(stack) && ItemStackData.read(stack).getInt("HitCount") == 5) {
                                return 1.0F;
                            }
                            return 0.0F;
                        }
                );
            });
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("29");
        registrar.playToClient(ClientboundPlayerPossession.TYPE, ClientboundPlayerPossession.STREAM_CODEC, ClientboundPlayerPossession::handle);
        registrar.playToServer(ServerboundReleasePossession.TYPE, ServerboundReleasePossession.STREAM_CODEC, ServerboundReleasePossession::handle);
        registrar.playToClient(ClientboundGroundStuckKnockoutFx.TYPE, ClientboundGroundStuckKnockoutFx.STREAM_CODEC, ClientboundGroundStuckKnockoutFx::handle);
        registrar.playToClient(ClientboundHerobrinePortalFx.TYPE, ClientboundHerobrinePortalFx.STREAM_CODEC, ClientboundHerobrinePortalFx::handle);
        registrar.playToClient(ClientboundHerobrineAssistanceFx.TYPE, ClientboundHerobrineAssistanceFx.STREAM_CODEC, ClientboundHerobrineAssistanceFx::handle);
        registrar.playToClient(ClientboundEnderAegisSparkFx.TYPE, ClientboundEnderAegisSparkFx.STREAM_CODEC, ClientboundEnderAegisSparkFx::handle);
        registrar.playToClient(ClientboundEliteHerobrineFx.TYPE, ClientboundEliteHerobrineFx.STREAM_CODEC, ClientboundEliteHerobrineFx::handle);
        registrar.playToClient(ClientboundObsidianArmorAnimation.TYPE, ClientboundObsidianArmorAnimation.STREAM_CODEC, ClientboundObsidianArmorAnimation::handle);
        registrar.playToClient(ClientboundHerobrineTransformation.TYPE, ClientboundHerobrineTransformation.STREAM_CODEC, ClientboundHerobrineTransformation::handle);
        registrar.playToClient(ClientboundInvasionCountdown.TYPE, ClientboundInvasionCountdown.STREAM_CODEC, ClientboundInvasionCountdown::handle);
        registrar.playToClient(ClientboundTransporterCinematic.TYPE, ClientboundTransporterCinematic.STREAM_CODEC, ClientboundTransporterCinematic::handle);
        registrar.playToServer(ServerboundCapeInput.TYPE, ServerboundCapeInput.STREAM_CODEC, ServerboundCapeInput::handle);
        registrar.playToClient(ClientboundShrineCinematic.TYPE, ClientboundShrineCinematic.STREAM_CODEC, ClientboundShrineCinematic::handle);
        registrar.playToClient(ClientboundRealmCinematic.TYPE, ClientboundRealmCinematic.STREAM_CODEC, ClientboundRealmCinematic::handle);
        registrar.playToClient(ClientboundVoidMobCut.TYPE, ClientboundVoidMobCut.STREAM_CODEC, ClientboundVoidMobCut::handle);
        registrar.playToClient(ClientboundEnderEyePillars.TYPE, ClientboundEnderEyePillars.STREAM_CODEC, ClientboundEnderEyePillars::handle);
    }
}
