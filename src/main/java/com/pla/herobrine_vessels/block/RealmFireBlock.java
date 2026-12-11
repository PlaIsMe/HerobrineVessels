package com.pla.herobrine_vessels.block;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** A persistent visual flame anchor. Ordinary block placement can replace it; fluids cannot. */
public final class RealmFireBlock extends Block implements LiquidBlockContainer {
    public RealmFireBlock() {
        super(Properties.of().mapColor(MapColor.FIRE).replaceable().noCollission().noOcclusion()
                .strength(-1, 3600000).lightLevel(state -> 15).noLootTable().pushReaction(PushReaction.BLOCK));
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    @Override public boolean canBeReplaced(BlockState state, Fluid fluid) { return false; }
    // FlowingFluid bypasses canBeReplaced for non-solid blocks. Its container hook must reject flow too.
    @Override public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) { return false; }
    @Override public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) { return false; }
    @Override public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos,
            Player player, boolean harvest, FluidState fluid) { return false; }
    @Override public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return false;
    }
}
