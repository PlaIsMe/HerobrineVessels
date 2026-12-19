package com.pla.herobrine_vessels.block;

import com.pla.annoyinglib.init.AnnoyingLibModParticleTypes;
import com.pla.annoyinglib.init.AnnoyingLibModSounds;

import com.pla.herobrine_vessels.blockentity.ShadowObsidianLongPillarBlockEntity;
import com.pla.herobrine_vessels.clazz.HerobrineObsidianBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

public class ShadowObsidianLongPillarBlock extends HerobrineObsidianBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape PILLAR_SHAPE = box(6.0D, -16.0D, 12.0D, 10.0D, 32.0D, 16.0D);
    private static final int SPARK_INTERVAL_TICKS = 6;
    private static final int TRAP_SLOWNESS_AMPLIFIER = 8;
    private static final int TRAP_SLOWNESS_TICKS = 3;

    private final Map<Entity, PillarContact> contacts = new WeakHashMap<>();

    public ShadowObsidianLongPillarBlock() {
        super(Properties.of()
                .sound(SoundType.STONE)
                .offsetType(OffsetType.XYZ)
                .strength(3.0F, 50.0F)
                .noOcclusion()
                .hasPostProcess((blockstate, blockgetter, blockpos) -> true)
                .emissiveRendering((blockstate, blockgetter, blockpos) -> true)
                .isRedstoneConductor((blockstate, blockgetter, blockpos) -> false)
                .dynamicShape());
        super.registerDefaultState(
                super.getStateDefinition().any().setValue(FACING, Direction.NORTH)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockState getStateForPlacement(@NotNull BlockPlaceContext blockPlaceContext) {
        BlockState state = super.getStateForPlacement(blockPlaceContext);
        if (state == null) state = this.defaultBlockState();
        return state.setValue(FACING, blockPlaceContext.getHorizontalDirection().getOpposite());
    }

    public @NotNull VoxelShape getShape(@NotNull BlockState blockstate, @NotNull BlockGetter blockgetter, @NotNull BlockPos blockpos, @NotNull CollisionContext collisioncontext) {
        return PILLAR_SHAPE;
    }

    @Override
    public void customPlaceSound(ServerLevel serverLevel, BlockPos blockPos) {
        super.customPlaceSound(serverLevel, blockPos);
        serverLevel.playSound(
                null,
                blockPos.getX(), blockPos.getY(), blockPos.getZ(),
                AnnoyingLibModSounds.OB_PLACE.get(),
                SoundSource.BLOCKS,
                0.5F, 1.0F
        );
    }

    @Override
    public boolean conditionEveryTickEntityInside(Entity entity) {
        return entity.isAlive();
    }

    @Override
    public void customHurtLogic(Entity entity, Entity owner, ServerLevel serverLevel, BlockPos blockPos) {
        long tick = serverLevel.getGameTime();
        PillarContact contact = contacts.computeIfAbsent(entity, ignored -> new PillarContact());
        // Neighboring pillars trap the same entity without repeating effect refreshes.
        if (contact.tick != tick) {
            if (contact.tick != tick - 1 || tick - contact.sparkTick >= SPARK_INTERVAL_TICKS) {
                serverLevel.sendParticles(
                        AnnoyingLibModParticleTypes.SPARK.get(),
                        entity.getX(), entity.getY() + 1.5, entity.getZ() + 0.8,
                        5, 0, 0, 0, 0.1
                );
                contact.sparkTick = tick;
            }
            contact.tick = tick;
            contact.damageOwners.clear();

            if (entity instanceof Mob mob) {
                MobEffectInstance slowness = mob.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
                if (slowness == null || slowness.getAmplifier() < TRAP_SLOWNESS_AMPLIFIER
                        || (!slowness.isInfiniteDuration() && slowness.getDuration() <= 1)) {
                    mob.addEffect(new MobEffectInstance(
                            MobEffects.MOVEMENT_SLOWDOWN, TRAP_SLOWNESS_TICKS, TRAP_SLOWNESS_AMPLIFIER, false, false));
                }
                applyEpicFightShortStun(mob);
            }
        }

        // Distinct casters still get their own damage attempt.
        if (contact.damageOwners.add(owner == null ? null : owner.getUUID())) {
            DamageSource damageSource;
            if (owner instanceof Player player) {
                damageSource = serverLevel.damageSources().playerAttack(player);
            } else if (owner instanceof LivingEntity livingOwner) {
                damageSource = serverLevel.damageSources().mobAttack(livingOwner);
            } else {
                damageSource = serverLevel.damageSources().generic();
            }
            entity.hurt(damageSource, 1.0F);
        }

        entity.setDeltaMovement(Vec3.ZERO);
        if (entity.tickCount % 10 == 0 && entity instanceof LivingEntity livingEntity && Math.random() <= 0.2D) {
            livingEntity.knockback(1.0F, blockPos.getX() - entity.getX(), blockPos.getZ() - entity.getZ());
        }
    }

    private static final class PillarContact {
        private long tick = Long.MIN_VALUE;
        private long sparkTick;
        private final Set<UUID> damageOwners = new HashSet<>();
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pPos, @NotNull BlockState pState) {
        return new ShadowObsidianLongPillarBlockEntity(pPos, pState);
    }
}
