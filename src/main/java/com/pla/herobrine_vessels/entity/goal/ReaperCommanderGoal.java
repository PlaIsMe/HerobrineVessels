package com.pla.herobrine_vessels.entity.goal;

import com.pla.annoyinglib.entity.goal.AnimatedMobGoal;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.herobrine_vessels.entity.ReaperHerobrineEntity;
import java.util.EnumSet;

public final class ReaperCommanderGoal extends AnimatedMobGoal {
    private final ReaperHerobrineEntity mob;
    public ReaperCommanderGoal(ReaperHerobrineEntity mob) {
        super(mob);
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    @Override public boolean canUse() {
        return mob.getState() == 0 && !mob.isNoAi() && !isAnimationBusy() && !isAnimationStunned()
                && mob.getDragonCommandCooldown() == 0 && mob.isThunderDragonAvailable()
                && mob.getTarget() != null && mob.getTarget().isAlive()
                && mob.getSensing().hasLineOfSight(mob.getTarget());
    }
    @Override public void start() {
        mob.getNavigation().stop();
        mob.lookAt(mob.getTarget(), 70, 70);
        playGoalAnimation(RigAnimationId.POINT_LEFT_HAND_TOWARD, mob.getTarget());
    }
    @Override public boolean canContinueToUse() { return isGoalAnimationPlaying(RigAnimationId.POINT_LEFT_HAND_TOWARD); }
    @Override public void stop() { finishGoalAnimation(); }
}
