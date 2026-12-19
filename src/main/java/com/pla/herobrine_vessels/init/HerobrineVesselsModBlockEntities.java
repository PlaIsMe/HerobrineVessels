package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.herobrine_vessels.blockentity.CryingObsidianBlockEntity;
import com.pla.herobrine_vessels.blockentity.ObsidianBlockEntity;
import com.pla.herobrine_vessels.blockentity.ShadowObsidianBlockEntity;
import com.pla.herobrine_vessels.blockentity.ShadowObsidianLongPillarBlockEntity;
import com.pla.herobrine_vessels.blockentity.ShadowObsidianMiddlePillarBlockEntity;
import com.pla.herobrine_vessels.blockentity.ShadowObsidianShortPillarBlockEntity;
import com.pla.herobrine_vessels.blockentity.VoidSlashSpaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class HerobrineVesselsModBlockEntities {
    private HerobrineVesselsModBlockEntities() {}
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, HerobrineVessels.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidSlashSpaceBlockEntity>> VOID_SLASH_SPACE =
            REGISTRY.register("void_slash_space", () -> BlockEntityType.Builder.of(
                    VoidSlashSpaceBlockEntity::new, HerobrineVesselsModBlocks.VOID_SLASH_SPACE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShadowObsidianShortPillarBlockEntity>> SHADOW_OBSIDIAN_SHORT_PILLAR =
            REGISTRY.register("shadow_obsidian_short_pillar",
                    () -> BlockEntityType.Builder.of(
                            ShadowObsidianShortPillarBlockEntity::new,
                            HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_SHORT_PILLAR.get()
                    ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShadowObsidianMiddlePillarBlockEntity>> SHADOW_OBSIDIAN_MIDDLE_PILLAR =
            REGISTRY.register("shadow_obsidian_middle_pillar",
                    () -> BlockEntityType.Builder.of(
                            ShadowObsidianMiddlePillarBlockEntity::new,
                            HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_MIDDLE_PILLAR.get()
                    ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShadowObsidianLongPillarBlockEntity>> SHADOW_OBSIDIAN_LONG_PILLAR =
            REGISTRY.register("shadow_obsidian_long_pillar",
                    () -> BlockEntityType.Builder.of(
                            ShadowObsidianLongPillarBlockEntity::new,
                            HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_LONG_PILLAR.get()
                    ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShadowObsidianBlockEntity>> SHADOW_OBSIDIAN_BLOCK =
            REGISTRY.register("shadow_obsidian",
                    () -> BlockEntityType.Builder.of(
                            ShadowObsidianBlockEntity::new,
                            HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_BLOCK.get()
                    ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ObsidianBlockEntity>> OBSIDIAN_BLOCK =
            REGISTRY.register("obsidian",
                    () -> BlockEntityType.Builder.of(
                            ObsidianBlockEntity::new,
                            HerobrineVesselsModBlocks.OBSIDIAN_BLOCK.get()
                    ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CryingObsidianBlockEntity>> CRYING_OBSIDIAN_BLOCK =
            REGISTRY.register("crying_obsidian",
                    () -> BlockEntityType.Builder.of(
                            CryingObsidianBlockEntity::new,
                            HerobrineVesselsModBlocks.CRYING_OBSIDIAN_BLOCK.get()
                    ).build(null));

    public static void register(IEventBus modEventBus) {
        REGISTRY.register(modEventBus);
    }
}
