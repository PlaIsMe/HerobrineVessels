package com.pla.herobrine_vessels.entity.goal;

import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.herobrine_vessels.entity.LowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.LowShadowHerobrineCloneEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Regroup idle invasion members without replacing their combat or bound-clone goals. */
public final class FollowInvasionLeaderGoal extends Goal {
    private final Mob mob;
    private LivingEntity leader;

    public FollowInvasionLeaderGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!canRegroup()) return false;
        leader = HerobrineInvasion.leaderFor(mob);
        return leader != null && mob.distanceToSqr(leader) > 64.0D;
    }

    @Override
    public boolean canContinueToUse() {
        return canRegroup()
                && leader != null && leader.isAlive() && !leader.isRemoved()
                && mob.distanceToSqr(leader) > 16.0D;
    }

    private boolean canRegroup() {
        if (mob.isNoAi() || mob.isPassenger() || mob.getTarget() != null) return false;
        // Bound clones already follow their master and must remain available for healing/sacrifice.
        if (mob instanceof LowHerobrineCloneEntity clone) {
            return !clone.isHealing() && (clone.getPossessedByEntity() == null || !clone.getPossessedByEntity().isAlive());
        }
        if (mob instanceof LowShadowHerobrineCloneEntity clone) {
            return !clone.isHealing() && !clone.isSacrificing()
                    && (clone.getPossessedByEntity() == null || !clone.getPossessedByEntity().isAlive());
        }
        return true;
    }

    @Override
    public void tick() {
        if (mob.tickCount % 10 == 0) mob.getNavigation().moveTo(leader, 1.2D);
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        leader = null;
    }
}
