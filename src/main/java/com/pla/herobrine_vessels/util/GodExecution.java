package com.pla.herobrine_vessels.util;

import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigColliderAnchor;
import com.pla.annoyinglib.rig.RigStunnableEntity;
import com.pla.annoyinglib.rig.pose.RigPoseSampler;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.world.RealmProgression;
import com.pla.herobrine_vessels.config.HerobrineVesselsConfig;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import com.pla.herobrine_vessels.clazz.NullWeapon;
import com.pla.annoyinglib.compat.SmartNpc;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Short, interruptible grab; no persistent AI/gravity flags are changed on its victim. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class GodExecution {
    private record Hold(HerobrineEntity god, LivingEntity victim, long started) {}
    private static final Map<UUID, Hold> HELD = new HashMap<>();

    public static boolean begin(HerobrineEntity god, LivingEntity victim) {
        if (!god.onGround() || god.distanceToSqr(victim) > 9 || HELD.containsKey(victim.getUUID())) return false;
        if (victim instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        HELD.put(victim.getUUID(), new Hold(god, victim, god.level().getGameTime()));
        if (victim instanceof Mob mob && victim instanceof RigStunnableEntity) {
            mob.getNavigation().stop();
            RigAnimationController.beginChoreographyPose(mob, RigAnimationId.BEING_STRANGE, 34);
        }
        return true;
    }

    public static void release(HerobrineEntity god) {
        HELD.values().removeIf(hold -> {
            if (hold.god != god) return false;
            stop(hold); return true;
        });
    }

    /** Possession replaces an actual lethal outcome, after vanilla totem protection has run. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKilledTarget(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (event.isCanceled() || victim.level().isClientSide || victim.isRemoved() || victim.getHealth() > 0) return;
        if (!(victim instanceof ServerPlayer)
                && !(ModList.get().isLoaded("smart_npc") && SmartNpc.isSmartNpc(victim))) return;
        if (victim instanceof Player player && (player.isCreative() || player.isSpectator())) return;
        var attacker = event.getSource().getEntity();
        HerobrineEntity god = attacker instanceof HerobrineEntity owner ? owner
                : attacker instanceof NullWeapon weapon ? weapon.getGodSummoner() : null;
        if (god == null || !god.isAlive() || god.phase() != 1 || RealmProgression.inRealm(god)
                || god.getRandom().nextDouble() >= HerobrineVesselsConfig.HEROBRINE_POSSESS_RATE.get()) return;
        // The death callback precedes vanilla death/loot. Temporarily revive only to let the
        // existing possession path transfer the living player's inventory and session safely.
        float health = victim.getHealth();
        boolean possessed = false;
        victim.setHealth(1);
        try {
            possessed = HerobrineEntity.possessTarget(god, victim);
            if (possessed) event.setCanceled(true);
        } finally {
            if (!possessed) victim.setHealth(health);
        }
    }

    private static void stop(Hold hold) {
        if (hold.victim instanceof Mob mob) RigAnimationController.endChoreographyPose(mob);
    }

    @SubscribeEvent public static void stopped(ServerStoppedEvent event) {
        HELD.values().forEach(GodExecution::stop);
        HELD.clear();
    }

    @SubscribeEvent public static void livingTick(LivingEvent.LivingTickEvent event) {
        if (!event.getEntity().level().isClientSide && event.getEntity() instanceof Mob
                && HELD.containsKey(event.getEntity().getUUID())) event.setCanceled(true);
    }

    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var iterator = HELD.values().iterator();
        while (iterator.hasNext()) {
            Hold hold = iterator.next();
            HerobrineEntity god = hold.god;
            LivingEntity victim = hold.victim;
            int elapsed = (int)(god.level().getGameTime() - hold.started);
            if (god.isRemoved() || god.phase() != 1 || victim.isRemoved() || !victim.isAlive()
                    || god.level() != victim.level() || elapsed >= 34
                    || RigAnimationController.getActiveAnimationId(god) != RigAnimationId.GOD_STRANGE_ABILITY
                    || victim instanceof Player p && (p.isCreative() || p.isSpectator())) {
                stop(hold); iterator.remove(); continue;
            }
            Vec3 neck = RigPoseSampler.sample(god, RigAnimationId.GOD_STRANGE_ABILITY, elapsed,
                    RigColliderAnchor.LEFT_TOOL).origin();
            float yaw = god.getYRot() + 180;
            Vec3 headOffset = victim instanceof Mob && victim instanceof RigStunnableEntity
                    ? RigPoseSampler.sample(RigAnimationId.BEING_STRANGE, Math.min(elapsed, 23),
                        RigColliderAnchor.HEAD, Vec3.ZERO, yaw).origin().add(0, .2, 0)
                    : new Vec3(0, victim.getEyeHeight() - .15, 0);
            Vec3 feet = neck.subtract(headOffset);
            victim.setDeltaMovement(Vec3.ZERO); victim.fallDistance = 0;
            if (victim instanceof ServerPlayer player) player.connection.teleport(feet.x, feet.y, feet.z, yaw, 0);
            else victim.moveTo(feet.x, feet.y, feet.z, yaw, 0);
            victim.yBodyRot = yaw; victim.setYHeadRot(yaw);
            if (elapsed > 0 && elapsed < 26 && elapsed % 5 == 0) {
                victim.invulnerableTime = 0;
                // Drain without ending the hold before the authored neck-crack frame.
                if (victim.getHealth() > 1) victim.hurt(god.damageSources().mobAttack(god), Math.min(3, victim.getHealth() - 1));
            }
            if (elapsed == 26) {
                victim.invulnerableTime = 0;
                victim.hurt(god.damageSources().mobAttack(god), 8);
                stop(hold); iterator.remove();
            }
        }
    }
}
