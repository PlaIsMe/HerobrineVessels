package com.pla.herobrine_vessels.block;

import com.pla.herobrine_vessels.blockentity.VoidSlashSpaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlockEntities;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Reserves the original cells during a cut; cannot drop, flow, be placed into, or be pushed by pistons. */
public final class VoidSlashSpaceBlock extends Block implements EntityBlock {
    public VoidSlashSpaceBlock() {
        super(Properties.of().strength(-1, 3600000).noLootTable().noOcclusion().dynamicShape()
                .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)
                .isValidSpawn((s, l, p, e) -> false).pushReaction(PushReaction.BLOCK));
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.empty(); }
    @Override public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return level.getBlockEntity(pos) instanceof VoidSlashSpaceBlockEntity space ? space.collision() : Shapes.empty();
    }
    @Override public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.empty(); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new VoidSlashSpaceBlockEntity(pos, state); }
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != HerobrineVesselsModBlockEntities.VOID_SLASH_SPACE.get()) return null;
        return (l, p, s, be) -> VoidSlashSpaceBlockEntity.serverTick(l, p, s, (VoidSlashSpaceBlockEntity) be);
    }
    @Override public VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) { return Shapes.block(); }
}
