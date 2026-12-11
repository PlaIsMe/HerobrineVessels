package com.pla.herobrine_vessels.spawnhandler;

import net.minecraft.core.HolderLookup;

import net.neoforged.neoforge.event.tick.EntityTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.herobrine_vessels.world.RealmCinematicShots;
import com.pla.herobrine_vessels.network.ClientboundRealmCinematic;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.world.PlayerPossession;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.herobrine_vessels.config.HerobrineVesselsConfig;
import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import com.pla.herobrine_vessels.entity.LowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.LowShadowHerobrineCloneEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;
import com.pla.herobrine_vessels.network.ClientboundHerobrinePortalFx;
import com.pla.herobrine_vessels.util.HerobrinePortalUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import com.pla.annoyinglib.bossbar.StyledBossBar;
import com.pla.herobrine_vessels.util.HerobrineBossBars;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.level.LevelEvent;
import com.pla.annoyinglib.world.WorldEventQueue;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Per-level event state. Entity tags retain the deadline even while their chunks are unloaded. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class HerobrineInvasion extends SavedData {
    public static final String TITLE_KEY = "event.herobrine_vessels.invasion";
    private static final String DATA_ID = "herobrine_vessels_invasions";
    private static final String MEMBER_ID = "HerobrineInvasion";
    private static final String DEADLINE = "HerobrineInvasionDeadline";
    private static final String RECALL_STARTED = "HerobrineInvasionRecallStarted";
    private final Map<UUID, Invasion> invasions = new LinkedHashMap<>();

    private static final class Invasion {
        private final UUID id;
        private final UUID greg;
        private long deadline;
        private final int duration;
        private final Vec3 center;
        private boolean gregPresent = true;
        private final Set<UUID> members = new LinkedHashSet<>();
        private final StyledBossBar bar = HerobrineBossBars.invasion();

        private void updateCount() {
            int count = members.size() + (gregPresent ? 1 : 0);
            bar.setSubtitle(Component.translatable("event.herobrine_vessels.invasion.remaining", count));
            if (count == 0) bar.removeAllPlayers();
        }

        private Invasion(UUID id, UUID greg, long deadline, int duration, Vec3 center) {
            this.id = id;
            this.greg = greg;
            this.deadline = deadline;
            this.duration = duration;
            this.center = center;
        }
    }

    private void membershipChanged(Invasion invasion) {
        invasion.updateCount();
        setDirty();
    }

    public static HerobrineInvasion get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(HerobrineInvasion::new, (tag, registries) -> HerobrineInvasion.load(tag), null), DATA_ID);
    }

    public static void start(HerobrineGregEntity greg, Vec3 center) {
        if (!(greg.level() instanceof ServerLevel level)) return;
        int min = Math.min(HerobrineVesselsConfig.HEROBRINE_RECALL_MIN_TIME.get(), HerobrineVesselsConfig.HEROBRINE_RECALL_MAX_TIME.get());
        int max = Math.max(HerobrineVesselsConfig.HEROBRINE_RECALL_MIN_TIME.get(), HerobrineVesselsConfig.HEROBRINE_RECALL_MAX_TIME.get());
        int duration = Math.max(1, (min + level.random.nextInt(max - min + 1)) * 60 * 20);
        Invasion invasion = new Invasion(UUID.randomUUID(), greg.getUUID(), level.getGameTime() + duration, duration, center);
        HerobrineInvasion data = get(level);
        data.invasions.put(invasion.id, invasion);
        greg.getPersistentData().remove("InvasionRecallCast");
        greg.getPersistentData().remove("RecallCinematic");
        greg.getPersistentData().remove("InvasionFarewellSpoken");
        attach(greg, invasion);
        data.bindTimer(level, invasion);
        data.setDirty();
    }

    public static boolean isMember(Entity entity) {
        return entity.getPersistentData().hasUUID(MEMBER_ID);
    }

    /** Shorten active events in this dimension; never extend an event already closer to recall. */
    public static int finishWithin(ServerLevel level, int ticks) {
        HerobrineInvasion data = get(level);
        long now = level.getGameTime();
        long deadline = now + Math.max(1, ticks);
        int affected = 0;
        for (Invasion invasion : new ArrayList<>(data.invasions.values())) {
            if (invasion.deadline <= now || invasion.members.isEmpty() && !invasion.gregPresent) continue;
            data.bindTimer(level, invasion);
            WorldEventQueue.get(level).finishWithin(level, invasion.id, ticks);
            invasion.deadline = Math.min(invasion.deadline, deadline);
            invasion.bar.updateTimer(invasion.deadline - now, invasion.duration);
            for (Entity entity : level.getAllEntities()) {
                if (isMember(entity) && invasion.id.equals(entity.getPersistentData().getUUID(MEMBER_ID))) attach(entity, invasion);
            }
            affected++;
        }
        if (affected > 0) data.setDirty();
        return affected;
    }

    public static boolean sameInvasion(Entity first, Entity second) {
        return isMember(first) && isMember(second)
                && first.getPersistentData().getUUID(MEMBER_ID).equals(second.getPersistentData().getUUID(MEMBER_ID));
    }

    /** Called at ownership assignment, covering support summons, sacrifices and possessed Smart NPC clones. */
    public static void inherit(Entity owner, Entity child) {
        if (owner == null || !(owner.level() instanceof ServerLevel level) || !isMember(owner)) return;
        if (isMember(child) && !sameInvasion(owner, child)) return;
        Invasion invasion = get(level).invasions.get(owner.getPersistentData().getUUID(MEMBER_ID));
        if (invasion == null || invasion.deadline <= level.getGameTime()) return;
        attach(child, invasion);
        if (!(child instanceof HerobrineGregEntity) && level.getEntity(child.getUUID()) != null
                && invasion.members.add(child.getUUID())) get(level).membershipChanged(invasion);
    }

    /** Greg's existing fishing-hook escape interruption remains effective without freeing his invasion. */
    public static void detachGreg(HerobrineGregEntity greg) {
        if (greg.level() instanceof ServerLevel level && isMember(greg)) {
            HerobrineInvasion data = get(level);
            Invasion invasion = data.invasions.get(greg.getPersistentData().getUUID(MEMBER_ID));
            if (invasion != null && invasion.gregPresent) {
                invasion.gregPresent = false;
                data.membershipChanged(invasion);
            }
        }
        greg.getPersistentData().remove(MEMBER_ID);
        greg.getPersistentData().remove(DEADLINE);
        greg.getPersistentData().remove(RECALL_STARTED);
    }

    public static void joinNearbyPossessed(Mob clone) {
        if (!PlayerPossession.isVessel(clone) || isMember(clone) || !(clone.level() instanceof ServerLevel level)) return;
        Invasion nearest = null;
        double distance = 64 * 64;
        for (Invasion invasion : get(level).invasions.values()) {
            double candidate = clone.distanceToSqr(invasion.center);
            if (invasion.deadline > level.getGameTime() && candidate <= distance) { nearest = invasion; distance = candidate; }
        }
        if (nearest != null) { attach(clone, nearest); nearest.members.add(clone.getUUID()); get(level).membershipChanged(nearest); }
    }

    public static void detachMember(Entity entity) {
        if (entity.level() instanceof ServerLevel level && isMember(entity)) {
            Invasion invasion = get(level).invasions.get(entity.getPersistentData().getUUID(MEMBER_ID));
            if (invasion != null && invasion.members.remove(entity.getUUID())) get(level).membershipChanged(invasion);
        }
        entity.getPersistentData().remove(MEMBER_ID);
        entity.getPersistentData().remove(DEADLINE);
        entity.getPersistentData().remove(RECALL_STARTED);
    }

    private static void attach(Entity entity, Invasion invasion) {
        entity.getPersistentData().putUUID(MEMBER_ID, invasion.id);
        entity.getPersistentData().putLong(DEADLINE, invasion.deadline);
        if (entity instanceof Mob mob) mob.setPersistenceRequired();
        if (entity instanceof HerobrineMob herobrine) {
            herobrine.setRecallTicks((int) Math.max(0, invasion.deadline - entity.level().getGameTime()));
        }
    }

    public static boolean hasCombatants(HerobrineGregEntity greg) {
        if (!(greg.level() instanceof ServerLevel level) || !isMember(greg)) return false;
        Invasion invasion = get(level).invasions.get(greg.getPersistentData().getUUID(MEMBER_ID));
        return invasion != null && !invasion.members.isEmpty();
    }

    /** Stable leader ordering avoids a pair of elites following each other in circles. */
    @Nullable
    public static LivingEntity leaderFor(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level) || !isMember(mob)) return null;
        Invasion invasion = get(level).invasions.get(mob.getPersistentData().getUUID(MEMBER_ID));
        if (invasion == null) return null;
        for (UUID id : invasion.members) {
            Entity entity = level.getEntity(id);
            if (entity instanceof HerobrineMob leader && leader.isAlive() && !leader.isRemoved()) {
                return leader == mob ? null : leader;
            }
        }
        for (UUID id : invasion.members) {
            Entity entity = level.getEntity(id);
            if (entity instanceof LivingEntity leader && leader.isAlive() && !leader.isRemoved()) {
                return leader == mob ? null : leader;
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void onLivingTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LivingEntity livingEntity)) return;
        LivingEntity entity = livingEntity;
        if (!(entity.level() instanceof ServerLevel level)) return;
        // A possessed master can resolve from its UUID after the clone's join event on world reload.
        if (!isMember(entity)) {
            if (entity.tickCount % 20 != 1) return;
            if (entity instanceof LowHerobrineCloneEntity clone) inherit(clone.getPossessedByEntity(), clone);
            else if (entity instanceof LowShadowHerobrineCloneEntity clone) inherit(clone.getPossessedByEntity(), clone);
        }
        if (!isMember(entity)) return;
        long savedRemaining = entity.getPersistentData().getLong(DEADLINE) - level.getGameTime();
        if (savedRemaining > 60 && entity.tickCount % (savedRemaining > 200 ? 100 : 20) != 1) return;
        // Saved event state is authoritative when commands shorten the timer, including unloaded members.
        Invasion invasion = get(level).invasions.get(entity.getPersistentData().getUUID(MEMBER_ID));
        if (invasion != null) entity.getPersistentData().putLong(DEADLINE, invasion.deadline);
        long remaining = invasion == null ? 0 : invasion.deadline - level.getGameTime();
        if (entity instanceof HerobrineMob herobrine) herobrine.setRecallTicks((int) Math.max(0, remaining));
        if (entity instanceof HerobrineGregEntity greg) {
            // Match Greg's normal escape: cast at 60 ticks, portal/sink at 40, farewell at 1.
            if (remaining > 0 && remaining <= 60) {
                if (!greg.getPersistentData().getBoolean("RecallCinematic")) {
                    greg.getPersistentData().putBoolean("RecallCinematic", true);
                    RealmCinematicShots.focusNearby(level, greg.getId(), greg.getUUID(), greg.position().add(0, 1.1, 0),
                            greg.getYRot(), 30, (int)remaining, 8, ClientboundRealmCinematic.INVASION_LEAVE);
                }
                greg.playInvasionRecallAnimation();
            }
            if (remaining <= 1) greg.announceReturn();
        }
        if (remaining <= 0) {
            if (entity instanceof Mob clone && PlayerPossession.isVessel(clone)) {
                // Retry a temporarily unavailable dimension instead of destroying the player's cargo.
                PlayerPossession.returnToRealm(clone);
                event.setCanceled(true);
                return;
            }
            entity.discard();
            event.setCanceled(true);
            return;
        }
        if (remaining <= HerobrinePortalUtil.SHINK_TIME_START && !entity.getPersistentData().getBoolean(RECALL_STARTED)) {
            entity.getPersistentData().putBoolean(RECALL_STARTED, true);
            PacketDistributor.sendToPlayersTrackingEntity(entity, new ClientboundHerobrinePortalFx(entity.position()));
            entity.playSound(HerobrineVesselsModSounds.PORTAL_NATURAL.get(), 1.0F, 1.0F);
            HerobrinePortalUtil.sinkIntoGround(level, entity, 0.06);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (!(event.getLevel() instanceof ServerLevel level) || !isMember(entity)) return;
        Invasion invasion = get(level).invasions.get(entity.getPersistentData().getUUID(MEMBER_ID));
        entity.getPersistentData().putLong(DEADLINE, invasion == null ? level.getGameTime() : invasion.deadline);
        if (invasion != null && !(entity instanceof HerobrineGregEntity) && invasion.members.add(entity.getUUID())) get(level).membershipChanged(invasion);
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        Entity entity = event.getEntity();
        if (!(event.getLevel() instanceof ServerLevel level) || !isMember(entity)) return;
        // Unloading is not a kill. Preserve that member until it dies, is discarded, or the shared deadline expires.
        if (entity.getRemovalReason() == null || !entity.getRemovalReason().shouldDestroy()) return;
        HerobrineInvasion data = get(level);
        Invasion invasion = data.invasions.get(entity.getPersistentData().getUUID(MEMBER_ID));
        if (invasion != null) {
            if (invasion.members.remove(entity.getUUID())) data.membershipChanged(invasion);
            if (invasion.greg.equals(entity.getUUID()) && invasion.gregPresent) {
                invasion.gregPresent = false;
                data.membershipChanged(invasion);
            }
        }
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        HerobrineInvasion data = get(level);
        for (Invasion invasion : new ArrayList<>(data.invasions.values())) data.bindTimer(level, invasion);
    }

    private void bindTimer(ServerLevel level, Invasion invasion) {
        WorldEventQueue queue = WorldEventQueue.get(level);
        if (queue.find(invasion.id) == null) queue.activate(level, HerobrineWorldEvents.INVASION, invasion.id,
                Math.max(1, invasion.deadline - level.getGameTime()), new CompoundTag());
    }

    void end(UUID id) {
        Invasion ended = invasions.remove(id);
        if (ended != null) { ended.bar.removeAllPlayers(); setDirty(); }
    }

    void update(ServerLevel level, UUID eventId, long deadline) {
        Invasion invasion = invasions.get(eventId);
        if (invasion == null) { WorldEventQueue.get(level).cancel(level, eventId); return; }
        invasion.deadline = deadline;
        Entity greg = level.getEntity(invasion.greg);
        if (invasion.gregPresent && greg != null && !greg.isAlive()) {
            invasion.gregPresent = false;
            setDirty();
        }
        if (invasion.members.removeIf(memberId -> {
            Entity member = level.getEntity(memberId);
            return member != null && !member.isAlive();
        })) setDirty();
        long remaining = invasion.deadline - level.getGameTime();
        if (remaining <= 0 || invasion.members.isEmpty() && !invasion.gregPresent) {
            WorldEventQueue.get(level).cancel(level, invasion.id);
            return;
        }
        invasion.bar.updateTimer(remaining, invasion.duration);
        invasion.updateCount();
        Set<ServerPlayer> viewers = new LinkedHashSet<>();
        for (ServerPlayer player : level.players()) {
            boolean nearby = player.distanceToSqr(invasion.center) <= 128.0D * 128.0D;
            if (!nearby && invasion.gregPresent && greg != null) nearby = player.distanceToSqr(greg) <= 128.0D * 128.0D;
            if (!nearby) {
                for (UUID id : invasion.members) {
                    Entity member = level.getEntity(id);
                    if (member != null && player.distanceToSqr(member) <= 128.0D * 128.0D) {
                        nearby = true;
                        break;
                    }
                }
            }
            if (nearby && (!player.isSpectator() || PlayerPossession.isPossessed(player))) viewers.add(player);
        }
        for (ServerPlayer previous : new ArrayList<>(invasion.bar.getPlayers())) {
            if (!viewers.contains(previous)) invasion.bar.removePlayer(previous);
        }
        viewers.forEach(invasion.bar::addPlayer);
    }

    public static HerobrineInvasion load(CompoundTag tag) {
        HerobrineInvasion data = new HerobrineInvasion();
        for (Tag entry : tag.getList("Invasions", Tag.TAG_COMPOUND)) {
            CompoundTag saved = (CompoundTag) entry;
            Invasion invasion = new Invasion(saved.getUUID("Id"), saved.getUUID("Greg"), saved.getLong("Deadline"),
                    Math.max(1, saved.getInt("Duration")), new Vec3(saved.getDouble("X"), saved.getDouble("Y"), saved.getDouble("Z")));
            invasion.gregPresent = !saved.contains("GregPresent", Tag.TAG_BYTE) || saved.getBoolean("GregPresent");
            for (Tag member : saved.getList("Members", Tag.TAG_COMPOUND)) invasion.members.add(((CompoundTag) member).getUUID("Id"));
            data.invasions.put(invasion.id, invasion);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag events = new ListTag();
        for (Invasion invasion : invasions.values()) {
            CompoundTag saved = new CompoundTag();
            saved.putUUID("Id", invasion.id);
            saved.putUUID("Greg", invasion.greg);
            saved.putBoolean("GregPresent", invasion.gregPresent);
            saved.putLong("Deadline", invasion.deadline);
            saved.putInt("Duration", invasion.duration);
            saved.putDouble("X", invasion.center.x);
            saved.putDouble("Y", invasion.center.y);
            saved.putDouble("Z", invasion.center.z);
            ListTag members = new ListTag();
            for (UUID id : invasion.members) {
                CompoundTag member = new CompoundTag();
                member.putUUID("Id", id);
                members.add(member);
            }
            saved.put("Members", members);
            events.add(saved);
        }
        tag.put("Invasions", events);
        return tag;
    }
}
