package com.pla.herobrine_vessels.world;

import net.minecraft.world.entity.LivingEntity;

import net.neoforged.neoforge.event.tick.EntityTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.annoyinglib.rig.armor.ObsidianArmorController;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.LowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.LowShadowHerobrineCloneEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

/** One equipment roll per newly-created realm/God support clone. No new entity IDs needed. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class ArmoredLowClones {
    private static final String VARIANT = "GodArmoredLowClone", ROLLED = "GodArmorRolled", BURST = "GodArmorDeathTicks", DONE = "GodArmorDeathDone";
    public static boolean variant(Mob mob) { return mob.getPersistentData().getBoolean(VARIANT) && !PlayerPossession.isVessel(mob); }
    @SubscribeEvent public static void join(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getLevel() instanceof ServerLevel && event.getEntity() instanceof Mob saved
                && variant(saved) && saved.getPersistentData().contains(BURST)) {
            saved.getPersistentData().putBoolean("GodArmorRestartBurst", true);
        }
        if (event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel) || !(event.getEntity() instanceof Mob mob)
                || !(mob instanceof LowHerobrineCloneEntity || mob instanceof LowShadowHerobrineCloneEntity)
                || PlayerPossession.isVessel(mob) || mob.getPersistentData().getBoolean(ROLLED)
                || !RealmProgression.inRealm(mob) && !mob.getPersistentData().hasUUID("GodSupportOwner")) return;
        mob.getPersistentData().putBoolean(ROLLED, true);
        if (mob.getRandom().nextInt(4) != 0) return;
        boolean helmet = mob.getRandom().nextBoolean();
        EquipmentSlot slot = helmet ? EquipmentSlot.HEAD : EquipmentSlot.CHEST;
        mob.setItemSlot(slot, new ItemStack((helmet ? HerobrineVesselsModItems.HEROBRINE_OBSIDIAN_DIAMOND_HELMET
                : HerobrineVesselsModItems.HEROBRINE_OBSIDIAN_DIAMOND_CHESTPLATE).get()));
        mob.setDropChance(slot, 0); mob.getPersistentData().putBoolean(VARIANT, true);
    }
    /** Keeps the dying model for the authored 15-tick armor extension, then completes normal death. */
    public static boolean beginDeath(Mob mob) {
        if (!variant(mob) || mob.level().isClientSide || mob.getPersistentData().getBoolean(DONE)) return false;
        if (mob.getPersistentData().contains(BURST)) { mob.setHealth(1); return true; }
        mob.setHealth(1); mob.setInvulnerable(true); mob.setNoAi(true); mob.setTarget(null); mob.getNavigation().stop();
        mob.getPersistentData().putInt(BURST, 0);
        ObsidianArmorController.activateArmoredHerobrine(mob);
        return true;
    }
    @SubscribeEvent(priority = EventPriority.LOWEST) public static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity livingEntity)) return;
        if (!(livingEntity instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)
                || !mob.getPersistentData().contains(BURST)) return;
        if (mob.getPersistentData().getBoolean("GodArmorRestartBurst")) {
            mob.getPersistentData().remove("GodArmorRestartBurst");
            mob.getPersistentData().putInt(BURST, 0);
            ObsidianArmorController.clear(mob);
            ObsidianArmorController.activateArmoredHerobrine(mob);
        }
        int elapsed = mob.getPersistentData().getInt(BURST) + 1;
        mob.getPersistentData().putInt(BURST, elapsed); mob.setDeltaMovement(0, 0, 0);
        if (elapsed == 6 && !mob.getPersistentData().getBoolean("GodArmorExploded")) {
            mob.getPersistentData().putBoolean("GodArmorExploded", true);
            level.explode(mob, mob.getX(), mob.getY() + .9, mob.getZ(), 1.5F, Level.ExplosionInteraction.NONE);
        }
        if (elapsed >= ObsidianArmorController.DURATION_TICKS) {
            mob.getPersistentData().remove(BURST); mob.getPersistentData().putBoolean(DONE, true);
            ObsidianArmorController.clear(mob); mob.setInvulnerable(false); mob.setHealth(0);
            mob.die(mob.damageSources().generic());
        }
    }
}
