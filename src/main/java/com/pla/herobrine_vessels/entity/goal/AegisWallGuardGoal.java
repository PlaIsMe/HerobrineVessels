package com.pla.herobrine_vessels.entity.goal;

import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigShieldGuardController;
import com.pla.annoyinglib.rig.RigStunController;
import com.pla.herobrine_vessels.entity.AegisHerobrineEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import java.util.EnumSet;

/** A persistent, directional wall. RetargetCloserThreatGoal remains the target owner. */
public final class AegisWallGuardGoal extends Goal {
    private final AegisHerobrineEntity mob;
    public AegisWallGuardGoal(AegisHerobrineEntity mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    private boolean ready() {
        LivingEntity target = mob.getTarget();
        return mob.getState() == 0 && mob.isAlive() && !mob.isNoAi()
                && !mob.isElitePhaseTransition() && !mob.isRealmActivation()
                && !RigStunController.isStunned(mob) && mob.getGuardBreakTicks() == 0
                && target != null && target.isAlive() && RigShieldGuardController.hasAegisMainhand(mob);
    }
    @Override public boolean canUse() { return ready() && !RigAnimationController.hasActiveAnimation(mob); }
    @Override public boolean canContinueToUse() { return ready() && RigShieldGuardController.isGuarding(mob); }
    @Override public void start() { RigShieldGuardController.start(mob, 1200, 10000, mob.getTarget()); }
    @Override public boolean requiresUpdateEveryTick() { return true; }
    @Override public void tick() {
        mob.getNavigation().stop();
        LivingEntity target = mob.getTarget();
        if (target == null) return;
        float yaw = (float)(Mth.atan2(target.getZ() - mob.getZ(), target.getX() - mob.getX()) * 180 / Math.PI) - 90;
        mob.setYRot(Mth.approachDegrees(mob.getYRot(), yaw, 10));
        mob.yBodyRot = mob.getYRot();
        mob.setYHeadRot(mob.getYRot());
        mob.getLookControl().setLookAt(target, 10, 20);
    }
    @Override public void stop() {
        RigShieldGuardController.stop(mob);
        RigAnimationController.stop(mob, RigAnimationId.AEGIS_HEROBRINE_GUARD);
    }
}
