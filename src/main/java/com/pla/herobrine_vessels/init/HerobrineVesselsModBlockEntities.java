package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.blockentity.VoidSlashSpaceBlockEntity;

import com.pla.herobrine_vessels.blockentity.CryingObsidianBlockEntity;
import com.pla.herobrine_vessels.blockentity.ShadowObsidianLongPillarBlockEntity;
import com.pla.herobrine_vessels.blockentity.ObsidianBlockEntity;
import com.pla.herobrine_vessels.blockentity.ShadowObsidianBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class HerobrineVesselsModBlockEntities {
    private HerobrineVesselsModBlockEntities() {}
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, HerobrineVessels.MOD_ID);

    public static final RegistryObject<BlockEntityType<VoidSlashSpaceBlockEntity>> VOID_SLASH_SPACE =
            REGISTRY.register("void_slash_space", () -> BlockEntityType.Builder.of(
                    VoidSlashSpaceBlockEntity::new, HerobrineVesselsModBlocks.VOID_SLASH_SPACE.get()).build(null));

    public static final RegistryObject<BlockEntityType<ShadowObsidianLongPillarBlockEntity>> SHADOW_OBSIDIAN_SHORT_PILLAR =
            REGISTRY.register("shadow_obsidian_short_pillar",
                    () -> BlockEntityType.Builder.of(
                            ShadowObsidianLongPillarBlockEntity::new,
                            HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_SHORT_PILLAR.get()
                    ).build(null));
    public static final RegistryObject<BlockEntityType<ShadowObsidianLongPillarBlockEntity>> SHADOW_OBSIDIAN_MIDDLE_PILLAR =
            REGISTRY.register("shadow_obsidian_middle_pillar",
                    () -> BlockEntityType.Builder.of(
                            ShadowObsidianLongPillarBlockEntity::new,
                            HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_MIDDLE_PILLAR.get()
                    ).build(null));
    public static final RegistryObject<BlockEntityType<ShadowObsidianLongPillarBlockEntity>> SHADOW_OBSIDIAN_LONG_PILLAR =
            REGISTRY.register("shadow_obsidian_long_pillar",
                    () -> BlockEntityType.Builder.of(
                            ShadowObsidianLongPillarBlockEntity::new,
                            HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_LONG_PILLAR.get()
                    ).build(null));
    public static final RegistryObject<BlockEntityType<ShadowObsidianBlockEntity>> SHADOW_OBSIDIAN_BLOCK =
            REGISTRY.register("shadow_obsidian",
                    () -> BlockEntityType.Builder.of(
                            ShadowObsidianBlockEntity::new,
                            HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_BLOCK.get()
                    ).build(null));
    public static final RegistryObject<BlockEntityType<ObsidianBlockEntity>> OBSIDIAN_BLOCK =
            REGISTRY.register("obsidian",
                    () -> BlockEntityType.Builder.of(
                            ObsidianBlockEntity::new,
                            HerobrineVesselsModBlocks.OBSIDIAN_BLOCK.get()
                    ).build(null));
    public static final RegistryObject<BlockEntityType<CryingObsidianBlockEntity>> CRYING_OBSIDIAN_BLOCK =
            REGISTRY.register("crying_obsidian",
                    () -> BlockEntityType.Builder.of(
                            CryingObsidianBlockEntity::new,
                            HerobrineVesselsModBlocks.CRYING_OBSIDIAN_BLOCK.get()
                    ).build(null));

    public static void register(IEventBus modEventBus) {
        REGISTRY.register(modEventBus);
    }
}
