package com.pla.herobrine_vessels.entity.goal;
import com.pla.herobrine_vessels.world.RealmProgression;
import com.pla.herobrine_vessels.world.PlayerPossession;

import com.pla.herobrine_vessels.entity.LowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.LowShadowHerobrineCloneEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;

import com.pla.herobrine_vessels.clazz.HerobrineMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.ArrayList;
import java.util.List;

public class HerobrineHealingGoal extends Goal {
    private static final float HEALING_HEALTH_THRESHOLD = 0.5F;

    private final HerobrineMob mob;

    public HerobrineHealingGoal(HerobrineMob mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        if (this.mob.level().isClientSide || !this.mob.isAlive() || this.mob.isRemoved() || this.mob.isDeadOrDying()) return false;
        if (this.mob.isSacrificing() || this.mob.isHealing() || this.mob.getHealingCooldown() > 0) return false;

        // Only start healing when health is below 50%.
        if (this.mob.getHealth() >= this.mob.getMaxHealth() * HEALING_HEALTH_THRESHOLD) return false;

        return !getAvailableHealingClones().isEmpty();
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        if (!(this.mob.level() instanceof ServerLevel)) return;
        if (this.mob.getHealth() >= this.mob.getMaxHealth() * HEALING_HEALTH_THRESHOLD) return;

        List<Entity> healingClones = getAvailableHealingClones();

        if (healingClones.isEmpty()) return;
        Entity chosen = healingClones.get(this.mob.getRandom().nextInt(healingClones.size()));

        if (RealmProgression.inRealm(mob) && chosen != null && !mob.getAliveBoundPossessedHerobrines().contains(chosen)
                && !mob.boundPossessed(chosen)) return;
        if (!startHealingWith(chosen)) {
            this.mob.setHealing(false);
            return;
        }

        this.mob.setHealing(true);
        chosen.playSound(HerobrineVesselsModSounds.HEROBRINE_UNDERSTOOD.get(),1.0F,1.0F);
    }

    private List<Entity> getAvailableHealingClones() {
        List<Entity> available = new ArrayList<>();

        List<? extends Entity> candidates = RealmProgression.inRealm(mob)
                ? mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(32), e ->
                    e.isAlive() && !PlayerPossession.isVessel(e) && (e instanceof LowHerobrineCloneEntity || e instanceof LowShadowHerobrineCloneEntity))
                : this.mob.getAliveBoundPossessedHerobrines();
        for (Entity entity : candidates) {
            if (entity instanceof LowShadowHerobrineCloneEntity lowShadow) {
                if (!lowShadow.isHealing()) available.add(lowShadow);
                continue;
            }

            if (entity instanceof LowHerobrineCloneEntity low) {
                if (!low.isHealing()) available.add(low);
            }
        }

        return available;
    }

    private boolean startHealingWith(Entity chosen) {
        if (chosen instanceof LowShadowHerobrineCloneEntity lowShadow) {
            if (lowShadow.isHealing()) return false;

            lowShadow.setPossessedByEntity(this.mob);
            lowShadow.setPossessedByUuid(this.mob.getUUID());
            lowShadow.setSacrificing(false);
            lowShadow.setHealing(true);
            lowShadow.setNoAi(true);
            return true;
        }

        if (chosen instanceof LowHerobrineCloneEntity low) {
            if (low.isHealing()) return false;

            low.setPossessedByEntity(this.mob);
            low.setPossessedByUuid(this.mob.getUUID());
            low.setHealing(true);
            low.setNoAi(true);
            return true;
        }

        return false;
    }

}
