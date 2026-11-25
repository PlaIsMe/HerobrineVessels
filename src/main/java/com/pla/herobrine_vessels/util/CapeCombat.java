package com.pla.herobrine_vessels.util;

import com.pla.herobrine_vessels.entity.HerobrineEntity;
import com.pla.herobrine_vessels.clazz.NullWeapon;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;

/** Owner checks shared by the existing God effects and their player-cast versions. */
public final class CapeCombat {
    private CapeCombat() {}
    public static boolean active(LivingEntity caster) {
        return caster.isAlive() && (caster instanceof HerobrineEntity god ? god.phase() == 1 : caster instanceof Player);
    }
    public static boolean canHit(LivingEntity caster, LivingEntity target) {
        if (caster == target || !target.isAlive() || target.isSpectator()
                || target instanceof Player p && p.isCreative()) return false;
        if (target instanceof NullWeapon weapon && weapon.getOrbitOwner() == caster) return false;
        if (caster instanceof HerobrineEntity || caster instanceof com.pla.herobrine_vessels.entity.ShadowHerobrineEntity) return !HerobrineUtil.isHerobrineFaction(target);
        if (caster.isAlliedTo(target) || target.isAlliedTo(caster)) return false;
        if (target instanceof TamableAnimal pet && caster.getUUID().equals(pet.getOwnerUUID())) return false;
        return !(caster instanceof Player player && target instanceof Player other) || player.canHarmPlayer(other);
    }
}
