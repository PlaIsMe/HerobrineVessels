package com.pla.herobrine_vessels.world;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.herobrine_vessels.entity.LowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.LowShadowHerobrineCloneEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;
import com.pla.herobrine_vessels.network.ClientboundHerobrinePortalFx;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.herobrine_vessels.util.HerobrinePortalUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import java.util.function.Function;

/** Saved portal recall: the existing sink motion runs before any dimension transfer. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class GodRecall {
    public static final int SINK_TICKS = HerobrinePortalUtil.SHINK_TIME_START;
    private static final String PENDING = "GodRecallPending";
    private static final String RETRY = "GodRecallRetryAt";
    private GodRecall() {}

    public static void openPortal(LivingEntity entity) {
        HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity),
                new ClientboundHerobrinePortalFx(entity.position()));
        entity.playSound(HerobrineVesselsModSounds.PORTAL_NATURAL.get(), 1, 1);
        HerobrinePortalUtil.clearRiseTransitionData(entity);
        HerobrinePortalUtil.sinkIntoGround((ServerLevel) entity.level(), entity, .06);
    }

    public static void begin(Mob mob, boolean bossEntry) {
        if (mob.getPersistentData().getBoolean(PENDING)) return;
        HerobrineInvasion.detachMember(mob);
        if (mob instanceof HerobrineMob herobrine) { herobrine.setNeverRecall(true); herobrine.setInitialSpawn(false); }
        if (mob instanceof LowHerobrineCloneEntity low) low.setInitialSpawn(false);
        if (mob instanceof LowShadowHerobrineCloneEntity low) low.setInitialSpawn(false);
        mob.getNavigation().stop(); mob.setTarget(null);
        mob.getPersistentData().putBoolean(PENDING, true);
        if (PlayerPossession.isVessel(mob)) mob.getPersistentData().putBoolean(RealmProgression.BOSS_ENTRY, bossEntry);
        openPortal(mob);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void tick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)
                || !mob.getPersistentData().getBoolean(PENDING)) return;
        var tag = mob.getPersistentData();
        // Reapply transient physics flags after a chunk/server reload.
        mob.noPhysics = true; mob.setNoGravity(true); mob.setInvulnerable(true); mob.setNoAi(true);
        if (tag.getInt(HerobrinePortalUtil.NBT_SINK_TICKS) < SINK_TICKS) return;
        tag.putDouble(HerobrinePortalUtil.NBT_SINK_SPEED, 0);
        if (level.getGameTime() < tag.getLong(RETRY)) return;
        tag.putLong(RETRY, level.getGameTime() + 20);
        tag.remove(PENDING);
        boolean moved = PlayerPossession.isVessel(mob) ? PlayerPossession.returnToRealm(mob) : transferNpc(level, mob);
        if (moved) event.setCanceled(true);
        else tag.putBoolean(PENDING, true); // Keep player cargo safe if the destination is temporarily unavailable.
    }

    private static boolean transferNpc(ServerLevel source, Mob mob) {
        ServerLevel realm = source.getServer().getLevel(VesselsRealm.KEY);
        if (realm == null) return false;
        Vec3 at = VesselsRealm.prepareEntry(realm).add(5, 0, 5);
        var original = mob.getPersistentData().copy();
        HerobrinePortalUtil.cancelSinkTransition(mob);
        Entity moved = mob.changeDimension(realm, new ITeleporter() {
            @Override public Entity placeEntity(Entity entity, ServerLevel from, ServerLevel to, float yaw,
                                                Function<Boolean, Entity> reposition) {
                Entity result = reposition.apply(false);
                if (result != null) result.moveTo(at.x, at.y, at.z, yaw, 0);
                return result;
            }
        });
        if (moved == null) { mob.getPersistentData().merge(original); return false; }
        moved.getPersistentData().remove(RETRY);
        moved.getPersistentData().remove("TrueHerobrineMaster");
        moved.getPersistentData().remove("GodSupportOwner");
        moved.getPersistentData().putBoolean("VesselRealmResident", true);
        return true;
    }
}
