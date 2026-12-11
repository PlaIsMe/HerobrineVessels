package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.herobrine_vessels.block.CryingObsidianBlock;
import com.pla.herobrine_vessels.block.VoidSlashSpaceBlock;
import com.pla.herobrine_vessels.block.EndFireBlock;
import com.pla.herobrine_vessels.block.VesselFloorBlock;
import com.pla.herobrine_vessels.block.RealmFireBlock;
import com.pla.herobrine_vessels.block.ObsidianBlock;
import com.pla.herobrine_vessels.block.ShadowObsidianBlock;
import com.pla.herobrine_vessels.block.ShadowObsidianLongPillarBlock;
import com.pla.herobrine_vessels.block.ShadowObsidianMiddlePillarBlock;
import com.pla.herobrine_vessels.block.ShadowObsidianShortPillarBlock;

import com.pla.annoyinglib.block.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class HerobrineVesselsModBlocks {

    public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, HerobrineVessels.MOD_ID);
    public static final RegistryObject<Block> VOID_SLASH_SPACE = REGISTRY.register("void_slash_space", VoidSlashSpaceBlock::new);
    public static final RegistryObject<Block> REALM_FIRE = REGISTRY.register("realm_fire", RealmFireBlock::new);
    public static final RegistryObject<Block> VESSEL_FLOOR = REGISTRY.register("vessel_floor",
            VesselFloorBlock::new);

    public static final RegistryObject<Block> SHADOW_OBSIDIAN_SHORT_PILLAR = HerobrineVesselsModBlocks.REGISTRY.register("shadow_obsidian_short_pillar", ShadowObsidianShortPillarBlock::new);
    public static final RegistryObject<Block> SHADOW_OBSIDIAN_MIDDLE_PILLAR = HerobrineVesselsModBlocks.REGISTRY.register("shadow_obsidian_middle_pillar", ShadowObsidianMiddlePillarBlock::new);
    public static final RegistryObject<Block> SHADOW_OBSIDIAN_LONG_PILLAR = HerobrineVesselsModBlocks.REGISTRY.register("shadow_obsidian_long_pillar", ShadowObsidianLongPillarBlock::new);
    public static final RegistryObject<Block> SHADOW_OBSIDIAN_BLOCK = HerobrineVesselsModBlocks.REGISTRY.register("shadow_obsidian", ShadowObsidianBlock::new);
    public static final RegistryObject<Block> OBSIDIAN_BLOCK = HerobrineVesselsModBlocks.REGISTRY.register("obsidian", ObsidianBlock::new);
    public static final RegistryObject<Block> CRYING_OBSIDIAN_BLOCK = HerobrineVesselsModBlocks.REGISTRY.register("crying_obsidian", CryingObsidianBlock::new);
    public static final RegistryObject<EndFireBlock> END_FIRE = HerobrineVesselsModBlocks.REGISTRY.register(
            "end_fire",
            () -> new EndFireBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .replaceable().noCollission().instabreak()
                            .lightLevel(s -> 15)
                            .sound(SoundType.WOOL)
                            .pushReaction(PushReaction.DESTROY)
            )
    );
}
