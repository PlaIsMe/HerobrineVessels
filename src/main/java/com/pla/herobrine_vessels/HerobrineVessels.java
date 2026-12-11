package com.pla.herobrine_vessels;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;

import com.pla.herobrine_vessels.event.HerobrineVesselsModelPredicateProvider;
import com.pla.herobrine_vessels.loot.RitualFlintAndSteelLootModifier;
import net.minecraft.client.renderer.item.ItemProperties;
import com.pla.herobrine_vessels.network.*;
import com.pla.herobrine_vessels.init.*;
import com.pla.herobrine_vessels.config.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.config.ModConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.slf4j.Logger;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.Optional;

@Mod(HerobrineVessels.MOD_ID)
public class HerobrineVessels
{
    public static final String MOD_ID = "herobrine_vessels";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final SimpleChannel PACKET_HANDLER = NetworkRegistry
            .newSimpleChannel(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "main"), () -> "32", "32"::equals, "32"::equals);
    private static int messageID = 0;

    public HerobrineVessels(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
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
        MinecraftForge.EVENT_BUS.addGenericListener(Entity.class, HerobrineVesselsModCapabilities::attachEntityCapability);
        modEventBus.addListener(HerobrineVesselsModCapabilities::registerCapabilities);
        context.registerConfig(ModConfig.Type.COMMON, HerobrineVesselsConfig.SPEC, "herobrine_vessels-common.toml");
        context.registerConfig(ModConfig.Type.COMMON, HerobrineVesselsSpawnConfig.SPEC, "herobrine_vessels-spawns.toml");
        context.registerConfig(ModConfig.Type.CLIENT, HerobrineVesselsClientConfig.SPEC, "herobrine_vessels-client.toml");
        if (FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(this::clientSetup);
        }
    }

    public static <T> void addNetworkMessage(Class<T> oclass, BiConsumer<T, FriendlyByteBuf> biconsumer, Function<FriendlyByteBuf, T> function, BiConsumer<T, Supplier<NetworkEvent.Context>> biconsumer1) {
        HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID, oclass, biconsumer, function, biconsumer1);
        ++HerobrineVessels.messageID;
    }

    private void clientSetup(final FMLClientSetupEvent event) {

    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(com.pla.herobrine_vessels.spawnhandler.HerobrineWorldEvents::register);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class initer {
        @SubscribeEvent
        public static void init(FMLCommonSetupEvent event) {
            HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID++, ClientboundPlayerPossession.class,
                    ClientboundPlayerPossession::encode, ClientboundPlayerPossession::decode,
                    ClientboundPlayerPossession::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
            HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID++, ServerboundReleasePossession.class,
                    ServerboundReleasePossession::encode, ServerboundReleasePossession::decode,
                    ServerboundReleasePossession::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
            HerobrineVessels.addNetworkMessage(ClientboundGroundStuckKnockoutFx.class, ClientboundGroundStuckKnockoutFx::encode, ClientboundGroundStuckKnockoutFx::decode, ClientboundGroundStuckKnockoutFx::handle);
            HerobrineVessels.addNetworkMessage(ClientboundHerobrinePortalFx.class, ClientboundHerobrinePortalFx::encode, ClientboundHerobrinePortalFx::decode, ClientboundHerobrinePortalFx::handle);
            HerobrineVessels.addNetworkMessage(ClientboundHerobrineAssistanceFx.class, ClientboundHerobrineAssistanceFx::encode, ClientboundHerobrineAssistanceFx::decode, ClientboundHerobrineAssistanceFx::handle);
            HerobrineVessels.addNetworkMessage(ClientboundEnderAegisSparkFx.class, ClientboundEnderAegisSparkFx::encode, ClientboundEnderAegisSparkFx::decode, ClientboundEnderAegisSparkFx::handle);
            HerobrineVessels.addNetworkMessage(ClientboundEliteHerobrineFx.class, ClientboundEliteHerobrineFx::encode, ClientboundEliteHerobrineFx::decode, ClientboundEliteHerobrineFx::handle);
            HerobrineVessels.addNetworkMessage(ClientboundObsidianArmorAnimation.class, ClientboundObsidianArmorAnimation::encode, ClientboundObsidianArmorAnimation::decode, ClientboundObsidianArmorAnimation::handle);
            HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID++, ClientboundHerobrineTransformation.class,
                    ClientboundHerobrineTransformation::encode, ClientboundHerobrineTransformation::decode,
                    ClientboundHerobrineTransformation::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
            HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID++, ClientboundInvasionCountdown.class,
                    ClientboundInvasionCountdown::encode, ClientboundInvasionCountdown::decode,
                    ClientboundInvasionCountdown::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
            HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID++, ClientboundTransporterCinematic.class,
                    ClientboundTransporterCinematic::encode, ClientboundTransporterCinematic::decode,
                    ClientboundTransporterCinematic::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
            HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID++, ServerboundCapeInput.class,
                    ServerboundCapeInput::encode, ServerboundCapeInput::decode,
                    ServerboundCapeInput::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
            HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID++, ClientboundShrineCinematic.class,
                    ClientboundShrineCinematic::encode, ClientboundShrineCinematic::decode,
                    ClientboundShrineCinematic::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
            HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID++, ClientboundRealmCinematic.class,
                    ClientboundRealmCinematic::encode, ClientboundRealmCinematic::decode,
                    ClientboundRealmCinematic::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
            HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID++, ClientboundVoidMobCut.class,
                    ClientboundVoidMobCut::encode, ClientboundVoidMobCut::decode,
                    ClientboundVoidMobCut::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
            HerobrineVessels.PACKET_HANDLER.registerMessage(HerobrineVessels.messageID++, ClientboundEnderEyePillars.class,
                    ClientboundEnderEyePillars::encode, ClientboundEnderEyePillars::decode,
                    ClientboundEnderEyePillars::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        }
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                ItemProperties.register(
                        HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER.get(),
                        ResourceLocation.fromNamespaceAndPath(HerobrineVesselsModelPredicateProvider.RESOURCE_NAMESPACE, "second_form"),
                        (stack, level, entity, seed) -> {
                            if (stack.hasTag() && stack.getTag().getBoolean("SecondForm")) {
                                return 1.0F;
                            }
                            return 0.0F;
                        }
                );
                ItemProperties.register(
                        HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER.get(),
                        ResourceLocation.fromNamespaceAndPath(HerobrineVesselsModelPredicateProvider.RESOURCE_NAMESPACE, "snake_animation"),
                        (stack, level, entity, seed) -> {
                            if (stack.hasTag() && stack.getTag().getBoolean("SnakeAnimation")) {
                                return 1.0F;
                            }
                            return 0.0F;
                        }
                );
                ItemProperties.register(
                        HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER.get(),
                        ResourceLocation.fromNamespaceAndPath(HerobrineVesselsModelPredicateProvider.RESOURCE_NAMESPACE, "snake_animation_ready"),
                        (stack, level, entity, seed) -> {
                            if (stack.hasTag() && stack.getTag().getInt("HitCount") == 5) {
                                return 1.0F;
                            }
                            return 0.0F;
                        }
                );
            });
        }
    }
}
