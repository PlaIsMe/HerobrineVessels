package com.pla.herobrine_vessels.entity.goal;

import com.pla.annoyinglib.entity.goal.AnimatedMobGoal;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;

import com.pla.herobrine_vessels.entity.NullEntity;
import com.pla.herobrine_vessels.entity.NullSkeletonEntity;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.herobrine_vessels.util.HerobrinePortalUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class NullSummonSkeletonGoal extends AnimatedMobGoal {
    private static final int SUMMON_TICK = 46;
    private static final double RISE_SPEED = .08;
    private final NullEntity nullEntity;
    private boolean summoned;

    public NullSummonSkeletonGoal(NullEntity nullEntity) {
        super(nullEntity);
        this.nullEntity = nullEntity;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return canCast(this.nullEntity) && !this.isAnimationBusy()
                && (this.nullEntity.isSkeletonCasting() || this.nullEntity.hasRisingSkeletons()
                || this.nullEntity.canSummonNullSkeleton());
    }

    /**
     * Shared non-animation eligibility for alternate combat backends. The rig goal
     * adds its own busy-animation check; Epic Fight checks that through its attack goal.
     */
    public static boolean canStartSummoning(NullEntity nullEntity) {
        return canCast(nullEntity) && nullEntity.canSummonNullSkeleton();
    }

    private static boolean canCast(NullEntity nullEntity) {
        return nullEntity.level() instanceof ServerLevel && nullEntity.isAlive() && !nullEntity.isNoAi()
                && !nullEntity.isElitePhaseTransition() && !nullEntity.isRealmActivation()
                && !nullEntity.hasSpawnProtection() && !nullEntity.areSkeletonSlotsLoading();
    }

    @Override
    public boolean canContinueToUse() {
        return canCast(this.nullEntity) && this.isGoalAnimationPlaying(RigAnimationId.CAST_TOP)
                && (!this.summoned || this.nullEntity.hasRisingSkeletons());
    }

    @Override
    public void start() {
        this.summoned = this.nullEntity.hasRisingSkeletons() || this.nullEntity.getNullSkeletonSummonCooldown() > 0;
        if (!this.nullEntity.isSkeletonCasting()) {
            long now = this.nullEntity.level().getGameTime();
            this.nullEntity.setSkeletonCastStart(this.summoned ? now - SUMMON_TICK : now);
        }
        this.nullEntity.getNavigation().stop();
        this.playGoalAnimation(RigAnimationId.CAST_TOP, null);
    }

    @Override
    public void tick() {
        this.nullEntity.getNavigation().stop();
        this.nullEntity.setDeltaMovement(Vec3.ZERO);

        if (this.usesAnimationEvents()) {
            this.summoned = this.nullEntity.getNullSkeletonSummonCooldown() > 0;
        } else if (!this.summoned && this.nullEntity.skeletonCastAge() >= SUMMON_TICK) {
            this.summoned = true;
            summonSkeleton(this.nullEntity);
        }
    }

    @Override
    public void stop() {
        this.nullEntity.setSkeletonCastStart(-1L);
        RigAnimationController.stop(this.nullEntity, RigAnimationId.CAST_TOP);
        this.finishGoalAnimation();
        this.nullEntity.getNavigation().stop();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Nullable
    public static NullSkeletonEntity summonSkeleton(NullEntity nullEntity) {
        if (!(nullEntity.level() instanceof ServerLevel level) || !canStartSummoning(nullEntity)) return null;

        Vec3 forward = Vec3.directionFromRotation(0, nullEntity.getYRot());
        Vec3 right = new Vec3(forward.z, 0, -forward.x);
        NullSkeletonEntity left = nullEntity.getFirstWitherSkeleton() == null
                ? summonAt(level, nullEntity, forward, right.scale(-1)) : null;
        NullSkeletonEntity second = nullEntity.isAvailableWitherSkeletonSlot() && nullEntity.getSecondWitherSkeleton() == null
                ? summonAt(level, nullEntity, forward, right) : null;
        nullEntity.resetNullSkeletonSummonCooldown();
        return left != null ? left : second;
    }

    @Nullable
    private static NullSkeletonEntity summonAt(ServerLevel level, NullEntity nullEntity, Vec3 forward, Vec3 side) {
        NullSkeletonEntity skeleton = HerobrineVesselsModEntities.NULL_SKELETON.get().create(level);
        if (skeleton == null) return null;
        Vec3 spawnPosition = findGround(level, nullEntity, skeleton, forward, side);
        if (spawnPosition == null) return null;
        skeleton.setNullEntity(nullEntity);
        skeleton.moveTo(spawnPosition.x, spawnPosition.y, spawnPosition.z, nullEntity.getYRot(), nullEntity.getXRot());
        skeleton.finalizeSpawn(level, level.getCurrentDifficultyAt(skeleton.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        skeleton.setNoAi(true);
        HerobrinePortalUtil.spawnRising(level, skeleton, spawnPosition, RISE_SPEED);
        if (!level.addFreshEntity(skeleton)) return null;
        nullEntity.claimWitherSkeletonSlot(skeleton);

        if (nullEntity.getTarget() != null && nullEntity.getTarget().isAlive()) {
            skeleton.setTarget(nullEntity.getTarget());
        }
        return skeleton;
    }

    @Nullable
    private static Vec3 findGround(ServerLevel level, NullEntity caster, NullSkeletonEntity skeleton, Vec3 forward, Vec3 side) {
        for (int distance = 2; distance <= 4; distance++) {
            Vec3 column = caster.position().add(forward.scale(distance)).add(side.scale(1.25));
            BlockPos.MutableBlockPos floor = BlockPos.containing(column).mutable();
            floor.setY(Math.min(floor.getY(), level.getMaxBuildHeight() - 3));
            if (!level.hasChunkAt(floor)) continue;
            for (; floor.getY() >= level.getMinBuildHeight(); floor.move(Direction.DOWN)) {
                if (!level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) continue;
                Vec3 surface = Vec3.atBottomCenterOf(floor.above());
                AABB box = skeleton.getDimensions(skeleton.getPose()).makeBoundingBox(surface);
                if (level.getWorldBorder().isWithinBounds(box) && level.noCollision(skeleton, box)
                        && level.getEntitiesOfClass(NullSkeletonEntity.class, box.expandTowards(0, -2, 0)).isEmpty()) {
                    return surface;
                }
                break;
            }
        }
        return null;
    }
}
