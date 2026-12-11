package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.AegisHerobrineEntity;
import com.pla.herobrine_vessels.entity.ArmoredHerobrineEntity;
import com.pla.herobrine_vessels.entity.AvWarden;
import com.pla.herobrine_vessels.entity.BlackHoleEntity;
import com.pla.herobrine_vessels.entity.DragonThunderEntity;
import com.pla.herobrine_vessels.entity.HerobrineMeteoriteEntity;
import com.pla.herobrine_vessels.entity.EliteHerobrineKnockedEntity;
import com.pla.herobrine_vessels.entity.EnchantedEnderPearlEntity;
import com.pla.herobrine_vessels.entity.EnderAegisProjectile;
import com.pla.herobrine_vessels.entity.GlaiveHerobrineEntity;
import com.pla.herobrine_vessels.entity.Herobrine7Entity;
import com.pla.herobrine_vessels.entity.HerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.HerobrineDragonEntity;
import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import com.pla.herobrine_vessels.entity.BlackHoleDebrisEntity;
import com.pla.herobrine_vessels.entity.GodHandObsidianEntity;
import com.pla.herobrine_vessels.entity.HerobrineWatcherEntity;
import com.pla.herobrine_vessels.entity.VesselColossusEntity;
import com.pla.herobrine_vessels.entity.VesselSpikeEntity;
import com.pla.herobrine_vessels.entity.InfectedChrisEntity;
import com.pla.herobrine_vessels.entity.InfectedPlayerNpcEntity;
import com.pla.herobrine_vessels.entity.InfectedTheMostMoistBurrit0Entity;
import com.pla.herobrine_vessels.entity.LowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.LowShadowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.NullAxeEntity;
import com.pla.herobrine_vessels.entity.NullEntity;
import com.pla.herobrine_vessels.entity.NullHoeEntity;
import com.pla.herobrine_vessels.entity.NullPickaxeEntity;
import com.pla.herobrine_vessels.entity.NullShovelEntity;
import com.pla.herobrine_vessels.entity.NullSkeletonEntity;
import com.pla.herobrine_vessels.entity.NullSwordEntity;
import com.pla.herobrine_vessels.entity.PortalEntity;
import com.pla.herobrine_vessels.entity.ReaperHerobrineEntity;
import com.pla.herobrine_vessels.entity.ShadowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.ShadowHerobrineEntity;
import com.pla.herobrine_vessels.entity.SledgehammerHerobrineEntity;
import com.pla.herobrine_vessels.entity.SnakeBladeEntity;
import com.pla.herobrine_vessels.entity.SwordsmanHerobrineEntity;
import com.pla.herobrine_vessels.entity.TransporterHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.VoidSlashEntity;
import com.pla.herobrine_vessels.entity.VoidSlashTerrainEntity;

import com.pla.annoyinglib.entity.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, bus = Bus.MOD)
public class HerobrineVesselsModEntities {

    public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HerobrineVessels.MOD_ID);
    public static final RegistryObject<EntityType<VesselSpikeEntity>> VESSEL_SPIKE = register("vessel_spike",
            Builder.<VesselSpikeEntity>of(VesselSpikeEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(128).updateInterval(1).fireImmune());

    public static final RegistryObject<EntityType<VesselColossusEntity>> VESSEL_COLOSSUS = register("vessel_colossus",
            Builder.<VesselColossusEntity>of(VesselColossusEntity::new, MobCategory.MISC).sized(1, 1)
                    .clientTrackingRange(192).updateInterval(1).noSave().fireImmune());

    public static final RegistryObject<EntityType<HerobrineEntity>> HEROBRINE = register("herobrine", Builder.<HerobrineEntity>of(HerobrineEntity::new, MobCategory.CREATURE).fireImmune().sized(0.6F, 1.8F).clientTrackingRange(128).updateInterval(1));
    public static final RegistryObject<EntityType<BlackHoleDebrisEntity>> BLACK_HOLE_DEBRIS = register("black_hole_debris",
            Builder.<BlackHoleDebrisEntity>of(BlackHoleDebrisEntity::new, MobCategory.MISC).fireImmune().sized(.8F, .8F).clientTrackingRange(8).updateInterval(1));
    public static final RegistryObject<EntityType<GodHandObsidianEntity>> GOD_HAND_OBSIDIAN = register("god_hand_obsidian", Builder.<GodHandObsidianEntity>of(GodHandObsidianEntity::new, MobCategory.MISC).fireImmune().sized(.5F,.5F).clientTrackingRange(96).updateInterval(1));
    public static final RegistryObject<EntityType<HerobrineWatcherEntity>> HEROBRINE_WATCHER = register("herobrine_watcher", Builder.<HerobrineWatcherEntity>of(HerobrineWatcherEntity::new, MobCategory.MISC).fireImmune().sized(.6F, 1.8F).clientTrackingRange(96).updateInterval(1));

    public static final RegistryObject<EntityType<InfectedTheMostMoistBurrit0Entity>> INFECTED_THEMOSTMOISTBURRIT0 = register("infected_the_most_moist_burrit0", Builder.<InfectedTheMostMoistBurrit0Entity>of(InfectedTheMostMoistBurrit0Entity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(InfectedTheMostMoistBurrit0Entity::new).sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<InfectedPlayerNpcEntity>> INFECTED_PLAYER_NPC = register("infected_player_npc", Builder.<InfectedPlayerNpcEntity>of(InfectedPlayerNpcEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(InfectedPlayerNpcEntity::new).sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<InfectedChrisEntity>> INFECTED_CHRIS = register("infected_chris", Builder.<InfectedChrisEntity>of(InfectedChrisEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(InfectedChrisEntity::new).sized(0.6F, 1.8F));

    public static final RegistryObject<EntityType<EnderAegisProjectile>> ENDER_AEGIS_PROJECTILE = register("ender_aegis_projectile", Builder.<EnderAegisProjectile>of(EnderAegisProjectile::new, MobCategory.MISC).setCustomClientFactory(EnderAegisProjectile::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F));
    public static final RegistryObject<EntityType<VoidSlashTerrainEntity>> VOID_SLASH_TERRAIN = REGISTRY.register("void_slash_terrain",
            () -> EntityType.Builder.of(VoidSlashTerrainEntity::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(8).updateInterval(20).noSave().fireImmune().build("void_slash_terrain"));
    public static final RegistryObject<EntityType<VoidSlashEntity>> VOID_SLASH = REGISTRY.register("void_slash",() -> EntityType.Builder.of(VoidSlashEntity::new,MobCategory.MISC).sized(1.0F,0.5F).clientTrackingRange(10).updateInterval(1).setShouldReceiveVelocityUpdates(true).noSave().fireImmune().build("void_slash"));
    public static final RegistryObject<EntityType<EnchantedEnderPearlEntity>> ENCHANTED_ENDER_PEARL_PROJECTILE = register("projectile_enchanted_ender_pearl", Builder.<EnchantedEnderPearlEntity>of(EnchantedEnderPearlEntity::new, MobCategory.MISC).setCustomClientFactory(EnchantedEnderPearlEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F));

    public static final RegistryObject<EntityType<HerobrineCloneEntity>> HEROBRINE_CLONE = register("herobrine_clone", Builder.<HerobrineCloneEntity>of(HerobrineCloneEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(HerobrineCloneEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<ShadowHerobrineCloneEntity>> SHADOW_HEROBRINE_CLONE = register("shadow_herobrine_clone", Builder.<ShadowHerobrineCloneEntity>of(ShadowHerobrineCloneEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(ShadowHerobrineCloneEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<TransporterHerobrineCloneEntity>> TRANSPORTER_HEROBRINE_CLONE = register("transporter_herobrine_clone", Builder.<TransporterHerobrineCloneEntity>of(TransporterHerobrineCloneEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(TransporterHerobrineCloneEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<HerobrineGregEntity>> HEROBRINE_GREG = register("herobrine_greg", Builder.<HerobrineGregEntity>of(HerobrineGregEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(HerobrineGregEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<LowHerobrineCloneEntity>> LOW_HEROBRINE_CLONE = register("low_herobrine_clone", Builder.<LowHerobrineCloneEntity>of(LowHerobrineCloneEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(LowHerobrineCloneEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<LowShadowHerobrineCloneEntity>> LOW_SHADOW_HEROBRINE_CLONE = register("low_shadow_herobrine_clone", Builder.<LowShadowHerobrineCloneEntity>of(LowShadowHerobrineCloneEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(LowShadowHerobrineCloneEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<Herobrine7Entity>> HEROBRINE_7 = register("herobrine_7", Builder.<Herobrine7Entity>of(Herobrine7Entity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(256).setUpdateInterval(3).setCustomClientFactory(Herobrine7Entity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<ArmoredHerobrineEntity>> ARMORED_HEROBRINE = register("armored_herobrine", Builder.<ArmoredHerobrineEntity>of(ArmoredHerobrineEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(256).setUpdateInterval(3).setCustomClientFactory(ArmoredHerobrineEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<ShadowHerobrineEntity>> SHADOW_HEROBRINE = register("shadow_herobrine", Builder.<ShadowHerobrineEntity>of(ShadowHerobrineEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(ShadowHerobrineEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<GlaiveHerobrineEntity>> GLAIVE_HEROBRINE = register("glaive_herobrine", Builder.<GlaiveHerobrineEntity>of(GlaiveHerobrineEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(GlaiveHerobrineEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<ReaperHerobrineEntity>> REAPER_HEROBRINE = register("reaper_herobrine", Builder.<ReaperHerobrineEntity>of(ReaperHerobrineEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(ReaperHerobrineEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<SwordsmanHerobrineEntity>> SWORDSMAN_HEROBRINE = register("swordsman_herobrine", Builder.<SwordsmanHerobrineEntity>of(SwordsmanHerobrineEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(SwordsmanHerobrineEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<SledgehammerHerobrineEntity>> SLEDGEHAMMER_HEROBRINE = register("sledgehammer_herobrine", Builder.<SledgehammerHerobrineEntity>of(SledgehammerHerobrineEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(SledgehammerHerobrineEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<AegisHerobrineEntity>> AEGIS_HEROBRINE = register("aegis_herobrine", Builder.<AegisHerobrineEntity>of(AegisHerobrineEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(AegisHerobrineEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<EliteHerobrineKnockedEntity>> ELITE_HEROBRINE_KNOCKED = register("elite_herobrine_knocked", Builder.<EliteHerobrineKnockedEntity>of(EliteHerobrineKnockedEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(256).setUpdateInterval(3).setCustomClientFactory(EliteHerobrineKnockedEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<NullEntity>> NULL = register("null", Builder.<NullEntity>of(NullEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(NullEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<NullSwordEntity>> NULL_SWORD = register("null_sword", Builder.<NullSwordEntity>of(NullSwordEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(NullSwordEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<NullAxeEntity>> NULL_AXE = register("null_axe", Builder.<NullAxeEntity>of(NullAxeEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(NullAxeEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<NullPickaxeEntity>> NULL_PICKAXE = register("null_pickaxe", Builder.<NullPickaxeEntity>of(NullPickaxeEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(NullPickaxeEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<NullShovelEntity>> NULL_SHOVEL = register("null_shovel", Builder.<NullShovelEntity>of(NullShovelEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(NullShovelEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<NullHoeEntity>> NULL_HOE = register("null_hoe", Builder.<NullHoeEntity>of(NullHoeEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(NullHoeEntity::new).fireImmune().sized(0.6F, 1.8F));
    public static final RegistryObject<EntityType<AvWarden>> AV_WARDEN = register("av_warden", EntityType.Builder.<AvWarden>of(AvWarden::new, MobCategory.MONSTER).sized(0.9F, 2.9F).clientTrackingRange(16).fireImmune());

    public static final RegistryObject<EntityType<NullSkeletonEntity>> NULL_SKELETON = register("null_skeleton", Builder.<NullSkeletonEntity>of(NullSkeletonEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(NullSkeletonEntity::new).fireImmune().sized(0.6F, 1.8F));

    public static final RegistryObject<EntityType<BlackHoleEntity>> BLACK_HOLE = register("black_hole", Builder.<BlackHoleEntity>of(BlackHoleEntity::new, MobCategory.MISC).sized(6.0F, 3.0F).clientTrackingRange(192).updateInterval(1).fireImmune());

    public static final RegistryObject<EntityType<PortalEntity>> PORTAL = register("portal", Builder.<PortalEntity>of(PortalEntity::new, MobCategory.MISC).sized(PortalEntity.WIDTH, PortalEntity.HEIGHT).clientTrackingRange(64).updateInterval(1).fireImmune());
    public static final RegistryObject<EntityType<SnakeBladeEntity>> SNAKE_BLADE = register("snake_blade", Builder.<SnakeBladeEntity>of(SnakeBladeEntity::new, MobCategory.MISC).sized(0.1F, 0.1F));
    public static final RegistryObject<EntityType<DragonThunderEntity>> DRAGON_THUNDER = register("dragon_thunder", Builder.<DragonThunderEntity>of(DragonThunderEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(1));
    public static final RegistryObject<EntityType<HerobrineDragonEntity>> HEROBRINE_DRAGON = register("herobrine_dragon", Builder.of(HerobrineDragonEntity::new, MobCategory.CREATURE).sized(HerobrineDragonEntity.BASE_WIDTH, HerobrineDragonEntity.BASE_HEIGHT).clientTrackingRange(10).updateInterval(3));
    public static final RegistryObject<EntityType<HerobrineMeteoriteEntity>> HEROBRINE_METEORITE = register("herobrine_meteorite", Builder.<HerobrineMeteoriteEntity>of(HerobrineMeteoriteEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(2000).setUpdateInterval(3).setCustomClientFactory(HerobrineMeteoriteEntity::new).fireImmune().sized(1.0F, 1.0F));


    private static <T extends Entity> RegistryObject<EntityType<T>> register(String s, Builder<T> builder) {
        return HerobrineVesselsModEntities.REGISTRY.register(s, () -> {
            return builder.build(s);
        });
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(
                HerobrineVesselsModEntities.HEROBRINE_CLONE.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                HerobrineCloneEntity::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                HerobrineVesselsModEntities.SHADOW_HEROBRINE_CLONE.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ShadowHerobrineCloneEntity::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                HerobrineVesselsModEntities.TRANSPORTER_HEROBRINE_CLONE.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                TransporterHerobrineCloneEntity::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                HerobrineVesselsModEntities.HEROBRINE_GREG.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                HerobrineGregEntity::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                LowShadowHerobrineCloneEntity::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                HerobrineVesselsModEntities.HEROBRINE_7.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Herobrine7Entity::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                HerobrineVesselsModEntities.HEROBRINE_7.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Herobrine7Entity::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
        event.register(
                HerobrineVesselsModEntities.ARMORED_HEROBRINE.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ArmoredHerobrineEntity::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );

    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent entityAttributeCreationEvent) {
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.HEROBRINE_CLONE.get(), HerobrineCloneEntity.createAttributes().build());

        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.SHADOW_HEROBRINE_CLONE.get(), ShadowHerobrineCloneEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.TRANSPORTER_HEROBRINE_CLONE.get(), TransporterHerobrineCloneEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.HEROBRINE_7.get(), Herobrine7Entity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.HEROBRINE_WATCHER.get(), HerobrineWatcherEntity.createAttributes().build());

        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.INFECTED_CHRIS.get(), InfectedChrisEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.ARMORED_HEROBRINE.get(), ArmoredHerobrineEntity.createAttributes().build());

        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.INFECTED_THEMOSTMOISTBURRIT0.get(), InfectedTheMostMoistBurrit0Entity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.SHADOW_HEROBRINE.get(), ShadowHerobrineEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.GLAIVE_HEROBRINE.get(), GlaiveHerobrineEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.INFECTED_PLAYER_NPC.get(), InfectedPlayerNpcEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.REAPER_HEROBRINE.get(), ReaperHerobrineEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.SWORDSMAN_HEROBRINE.get(), SwordsmanHerobrineEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.SLEDGEHAMMER_HEROBRINE.get(), SledgehammerHerobrineEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.AEGIS_HEROBRINE.get(), AegisHerobrineEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.ELITE_HEROBRINE_KNOCKED.get(), EliteHerobrineKnockedEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.LOW_HEROBRINE_CLONE.get(), LowHerobrineCloneEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get(), LowShadowHerobrineCloneEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.NULL.get(), NullEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.NULL_SWORD.get(), NullSwordEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.NULL_AXE.get(), NullAxeEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.NULL_PICKAXE.get(), NullPickaxeEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.NULL_SHOVEL.get(), NullShovelEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.NULL_HOE.get(), NullHoeEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.HEROBRINE_GREG.get(), HerobrineGregEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.AV_WARDEN.get(), AvWarden.createAttributes().build());

        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.HEROBRINE_DRAGON.get(), HerobrineDragonEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.HEROBRINE_METEORITE.get(), HerobrineMeteoriteEntity.createAttributes().build());
        entityAttributeCreationEvent.put(HerobrineVesselsModEntities.NULL_SKELETON.get(), NullSkeletonEntity.createAttributes().build());

    }
}
