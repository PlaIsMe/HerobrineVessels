package com.pla.herobrine_vessels.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;

/** Solid realm foundation, including protection from Creative-mode player breaking. */
public final class VesselFloorBlock extends Block {
    public VesselFloorBlock() {
        super(Properties.ofFullCopy(Blocks.BEDROCK).mapColor(MapColor.COLOR_BLACK).noLootTable());
    }

    @Override public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos,
            Player player, boolean willHarvest, FluidState fluid) { return false; }

    @Override public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return false;
    }
}
