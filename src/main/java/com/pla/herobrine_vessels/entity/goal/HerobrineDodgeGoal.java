package com.pla.herobrine_vessels.entity.goal;

import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.annoyinglib.rig.RigStunController;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Damage requests the step immediately; the goal reserves movement for its eight-tick pose. */
public final class HerobrineDodgeGoal extends Goal {
    private static final RigAnimationId[] STEPS = {RigAnimationId.STEP_FORWARD,
            RigAnimationId.STEP_BACKWARD, RigAnimationId.STEP_LEFT, RigAnimationId.STEP_RIGHT};
    private final HerobrineMob mob;
    private RigAnimationId step;

    public HerobrineDodgeGoal(HerobrineMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public boolean tryDodge(DamageSource source) {
        if (!mob.canReactiveDodge() || mob.getDodgeCooldown() > 0 || mob.level().isClientSide
                || !mob.isAlive() || mob.isNoAi() || mob.isPassenger() || !mob.onGround()
                || mob.isElitePhaseTransition() || mob.isRealmActivation() || RigStunController.isStunned(mob)
                || (RigAnimationController.hasActiveAnimation(mob) && !RigAnimationController.hasActiveProfileAttack(mob))
                || source.getEntity() == null
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        Vec3 forward = Vec3.directionFromRotation(0, mob.getYRot());
        Vec3 left = new Vec3(forward.z, 0, -forward.x);
        Vec3[] directions = {forward, forward.scale(-1), left, left.scale(-1)};
        int first = mob.getRandom().nextInt(STEPS.length);
        for (int offset = 0; offset < STEPS.length; offset++) {
            int index = (first + offset) % STEPS.length;
            Vec3 movement = directions[index].scale(1.25);
            if (!mob.level().noCollision(mob, mob.getBoundingBox().expandTowards(movement))) continue;
            if (mob.level().noCollision(mob, mob.getBoundingBox().move(movement).move(0, -0.6, 0))) continue;
            step = STEPS[index];
            mob.getNavigation().stop();
            RigAnimationController.play(mob, RigAnimationSpecs.get(step).invulnerable(), null);
            if (RigAnimationController.getActiveAnimationId(mob) != step) { step = null; return false; }
            mob.setDodgeCooldown(40 + mob.getRandom().nextInt(81));
            return true;
        }
        return false;
    }

    @Override public boolean canUse() { return step != null && RigAnimationController.getActiveAnimationId(mob) == step; }
    @Override public boolean canContinueToUse() { return canUse() && mob.isAlive(); }
    @Override public boolean isInterruptable() { return false; }
    @Override public void tick() { mob.getNavigation().stop(); }
    @Override public void stop() { step = null; }
}
