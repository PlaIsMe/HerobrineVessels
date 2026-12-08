package com.pla.herobrine_vessels.entity.goal;

import com.pla.annoyinglib.entity.goal.AnimatedMobGoal;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.herobrine_vessels.entity.NullEntity;
import java.util.EnumSet;

/** First-form release uses the grounded pointing pose and the existing one-weapon recall policy. */
public final class NullGroundWeaponGoal extends AnimatedMobGoal {
    private final NullEntity mob;
    private int nextUse;
    public NullGroundWeaponGoal(NullEntity mob) {
        super(mob);
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        nextUse = 40;
    }
    @Override public boolean canUse() {
        return mob.getState() == 0 && mob.tickCount >= nextUse && !mob.isNoAi()
                && !isAnimationBusy() && !isAnimationStunned() && mob.getTarget() != null
                && mob.getTarget().isAlive() && !mob.getAvailableNullWeapons().isEmpty()
                && mob.getSensing().hasLineOfSight(mob.getTarget());
    }
    @Override public void start() {
        mob.getNavigation().stop();
        mob.lookAt(mob.getTarget(), 70, 70);
        playGoalAnimation(RigAnimationId.POINT_LEFT_HAND_TOWARD, mob.getTarget());
        nextUse = mob.tickCount + 120 + mob.getRandom().nextInt(121);
    }
    @Override public boolean canContinueToUse() { return isGoalAnimationPlaying(RigAnimationId.POINT_LEFT_HAND_TOWARD); }
    @Override public void stop() { finishGoalAnimation(); }
}
