package com.pla.herobrine_vessels.world;

import net.minecraft.world.level.portal.DimensionTransition;

import net.minecraft.world.item.Items;

import net.minecraft.core.HolderLookup;

import com.pla.annoyinglib.util.EnchantmentUtil;

import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.annoyinglib.init.AnnoyingLibModItems;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.herobrine_vessels.clazz.NullWeapon;
import com.pla.herobrine_vessels.config.HerobrineVesselsConfig;
import com.pla.herobrine_vessels.entity.*;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.mixin.EntitySectionsAccessor;
import com.pla.herobrine_vessels.mixin.ServerLevelEntitiesAccessor;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasionArrival;
import com.pla.herobrine_vessels.util.HerobrineUtil;
import com.pla.herobrine_vessels.util.ShrineIntro;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import com.pla.annoyinglib.bossbar.StyledBossBar;
import com.pla.herobrine_vessels.util.HerobrineBossBars;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import com.pla.herobrine_vessels.spawnhandler.HerobrineWorldEvents;
import com.pla.annoyinglib.world.WorldEventQueue;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.*;

/** One server-wide, persisted campaign. Wall-clock expiry is independent of loaded mobs/chunks. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class RealmProgression extends SavedData {
    public static final String ENCOUNTER = "VesselsRealmEncounter";
    public static final String BOSS_ENTRY = "VesselsBossEntry";
    private static final String REALM_DEATH = "RealmDeath";
    private static final String TRIAL_DEATH = "VesselsTrialDeath";
    private static final String[] ELITES = {"swordsman_herobrine", "aegis_herobrine", "glaive_herobrine",
            "reaper_herobrine", "sledgehammer_herobrine", "shadow_herobrine", "null"};
    private long vulnerableUntil, nextArrivalAt, ritualCooldown, emptySince;
    private boolean defeated, battle, guardianKilled, godKilled, pendingBattle;
    private UUID godId, guardianId, encounterId, shrineRitualId;
    private ResourceLocation manualBattleDimension;
    private int stage, waveTicks = 1200, summonTicks, missingGodTicks;
    private final Map<UUID, Integer> trials = new LinkedHashMap<>();
    private final Set<UUID> participants = new HashSet<>();
    private final Map<UUID, StyledBossBar> trialBars = new HashMap<>();
    private final StyledBossBar waves = HerobrineBossBars.realmTimer(text("reinforcements", 60));
    private static final Set<UUID> ALLOWED_TRANSFERS = new HashSet<>();

    public static RealmProgression get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(RealmProgression::new, (tag, registries) -> RealmProgression.load(tag), null), "herobrine_realm_progression");
    }
    public static boolean inRealm(Entity entity) { return entity.level().dimension() == VesselsRealm.KEY; }
    public static boolean realmMob(Entity entity) { return inRealm(entity) && entity instanceof Mob && (HerobrineUtil.isHerobrineFaction(entity) || entity instanceof HerobrineDragonEntity); }
    public static boolean weakClone(Entity entity) {
        return inRealm(entity) && !PlayerPossession.isVessel(entity) && (entity instanceof HerobrineCloneEntity
                || entity instanceof ShadowHerobrineCloneEntity || entity instanceof Herobrine7Entity
                || entity instanceof LowHerobrineCloneEntity || entity instanceof LowShadowHerobrineCloneEntity);
    }
    public static boolean normalRealmDeath(Entity entity) { return (realmMob(entity) || entity.getPersistentData().hasUUID(ENCOUNTER))
                && !PlayerPossession.isVessel(entity) && !(entity instanceof HerobrineEntity); }
    public boolean isDefeated() { return defeated; }
    public Component status(MinecraftServer server) {
        if (battle) return text("status_battle", stage(), ELITES.length);
        if (defeated) return text("status_peace").withStyle(ChatFormatting.GREEN);
        if (pendingBattle) return text("status_pending");
        if (godId != null) return text(god(server) == null ? "status_approaching" : "status_present");
        if (windowOpen()) return text("status_vulnerable", (vulnerableUntil - System.currentTimeMillis() + 59999) / 60000);
        return text("status_false_peace");
    }

    public boolean windowOpen() { return !defeated && vulnerableUntil > System.currentTimeMillis(); }
    public boolean battleActive() { return battle || pendingBattle; }
    public int stage() { return stage + 1; }
    public long windowDeadline() { return vulnerableUntil; }
    public boolean canSpawnGod() { return !defeated && !battle && godId == null; }
    public boolean canStartManualBattle() { return godId == null && !battleActive(); }
    public static MutableComponent text(String key, Object... args) { return Component.translatable("progression.herobrine_vessels." + key, args); }
    private static void announce(MinecraftServer server, String key, Object... args) {
        server.getPlayerList().broadcastSystemMessage(text(key, args).withStyle(ChatFormatting.RED), false);
    }

    public static RealmProgression load(CompoundTag tag) {
        RealmProgression data = new RealmProgression();
        data.vulnerableUntil = tag.getLong("VulnerableUntil"); data.nextArrivalAt = tag.getLong("NextArrivalAt");
        data.ritualCooldown = tag.getLong("RitualCooldown"); data.defeated = tag.getBoolean("Defeated");
        data.battle = tag.getBoolean("Battle"); data.pendingBattle = tag.getBoolean("PendingBattle");
        data.stage = Math.max(0, Math.min(6, tag.getInt("Stage"))); data.waveTicks = tag.contains("WaveTicks") ? tag.getInt("WaveTicks") : 1200;
        data.guardianKilled = tag.getBoolean("GuardianKilled"); data.godKilled = tag.getBoolean("GodKilled");
        if (tag.hasUUID("God")) data.godId = tag.getUUID("God");
        if (tag.hasUUID("Guardian")) data.guardianId = tag.getUUID("Guardian");
        if (tag.hasUUID("Encounter")) data.encounterId = tag.getUUID("Encounter");
        if (tag.hasUUID("ShrineRitual")) data.shrineRitualId = tag.getUUID("ShrineRitual");
        if (tag.contains("ManualBattleDimension")) {
            data.manualBattleDimension = ResourceLocation.tryParse(tag.getString("ManualBattleDimension"));
        }
        for (Tag entry : tag.getList("Trials", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag)entry;
            data.trials.put(t.getUUID("Player"), Math.max(1, t.getInt("Remaining")));
        }
        for (Tag entry : tag.getList("Participants", Tag.TAG_COMPOUND)) data.participants.add(((CompoundTag)entry).getUUID("Player"));
        // Reconnect grace starts when the server resumes, not during its downtime.
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("VulnerableUntil", vulnerableUntil); tag.putLong("NextArrivalAt", nextArrivalAt); tag.putLong("RitualCooldown", ritualCooldown);
        tag.putBoolean("Defeated", defeated); tag.putBoolean("Battle", battle); tag.putBoolean("PendingBattle", pendingBattle);
        tag.putInt("Stage", stage); tag.putInt("WaveTicks", waveTicks); tag.putBoolean("GuardianKilled", guardianKilled); tag.putBoolean("GodKilled", godKilled);
        if (godId != null) tag.putUUID("God", godId); if (guardianId != null) tag.putUUID("Guardian", guardianId); if (encounterId != null) tag.putUUID("Encounter", encounterId);
        if (manualBattleDimension != null) tag.putString("ManualBattleDimension", manualBattleDimension.toString());
        if (shrineRitualId != null) tag.putUUID("ShrineRitual", shrineRitualId);
        ListTag list = new ListTag();
        trials.forEach((id, ticks) -> { CompoundTag t = new CompoundTag(); t.putUUID("Player", id); t.putInt("Remaining", ticks); list.add(t); });
        tag.put("Trials", list); ListTag roster = new ListTag();
        participants.forEach(id -> { CompoundTag t = new CompoundTag(); t.putUUID("Player", id); roster.add(t); }); tag.put("Participants", roster);
        return tag;
    }

    private HerobrineEntity god(MinecraftServer server) {
        if (godId == null) return null;
        for (ServerLevel level : server.getAllLevels()) if (level.getEntity(godId) instanceof HerobrineEntity god) return god;
        return null;
    }
    private void openWindow(MinecraftServer server) {
        openWindow(server, true);
    }
    private void openWindow(MinecraftServer server, boolean announceOpening) {
        if (windowOpen()) return; // A second escape must not perpetually extend the global deadline.
        vulnerableUntil = System.currentTimeMillis() + Math.round(HerobrineVesselsConfig.REALM_VULNERABILITY_DAYS.get() * 86_400_000D);
        nextArrivalAt = System.currentTimeMillis() + arrivalInterval(); setDirty();
        if (announceOpening) announce(server, "window_open");
    }
    private static long arrivalInterval() { return Math.round(HerobrineVesselsConfig.GOD_ARRIVAL_CHECK_MINUTES.get() * 60_000); }

    /** Called only after the totem has restored the real player and inventory. */
    public static void restored(ServerPlayer player, boolean bossEntry) {
        if (!inRealm(player) || player.isCreative()) return;
        RealmProgression data = get(player.server);
        if (data.defeated) return;
        if (data.manualBattleDimension == null && (data.battle || bossEntry && data.windowOpen())) {
            data.pendingBattle = !data.battle; data.participants.add(player.getUUID());
        } else if (data.trials.putIfAbsent(player.getUUID(), 1200) == null) {
            player.sendSystemMessage(text("trial_started").withStyle(ChatFormatting.RED));
        }
        data.setDirty();
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        get(server).tick(server);
    }
    private void tick(MinecraftServer server) {
        long now = System.currentTimeMillis();
        if (vulnerableUntil != 0 && now >= vulnerableUntil) {
            vulnerableUntil = 0; nextArrivalAt = 0; setDirty(); announce(server, "window_closed");
            HerobrineEntity current = god(server);
            if (current != null && !current.isRealmBoss()) current.finishWithin(100);
            else if (godId != null) for (ServerLevel level : server.getAllLevels()) if (cancelQueuedArrival(level)) break;
        }
        if (defeated && server.getTickCount() % 20 == 0) {
            ensureExitPortal(server);
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (PlayerPossession.isPossessed(player)) PlayerPossession.restoreAfterVictory(player);

            }
        }
        tickTrials(server);
        if (!battle && !pendingBattle && server.getTickCount() % 20 != 0) return;
        HerobrineEntity current = god(server);
        if (godId != null && current == null && !godKilled) {
            missingGodTicks += battle || pendingBattle ? 1 : 20;
            if (missingGodTicks >= 1200) { godId = null; missingGodTicks = 0; if (battle) resetBattle(server); setDirty(); }
        } else missingGodTicks = 0;
        if (pendingBattle && !battle && current == null && godId == null) startBattle(server);
        if (battle) tickBattle(server, current);
        if (server.getTickCount() % 100 == 0 && windowOpen() && !battleActive() && godId == null && now >= nextArrivalAt) {
            nextArrivalAt = now + arrivalInterval(); setDirty();
            List<ServerPlayer> players = server.getPlayerList().getPlayers().stream()
                    .filter(p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.level().dimension() == Level.OVERWORLD).toList();
            if (!players.isEmpty() && server.overworld().random.nextDouble() < HerobrineVesselsConfig.GOD_ARRIVAL_CHANCE.get()) {
                ServerPlayer target = players.get(server.overworld().random.nextInt(players.size()));
                var landing = HerobrineInvasionArrival.findAround(target.serverLevel(), target.position());
                if (landing != null && spawnArrival(target.serverLevel(), landing.center(), landing.yaw(), 600)) announce(server, "arrival_warning");
            }
        }
        // Attach nearby possessed players to this arrival, without stealing an invasion's members.
        if (current != null && !current.isRealmBoss() && !inRealm(current) && current.phase() < 2 && server.getTickCount() % 20 == 0) {
            for (Mob mob : current.level().getEntitiesOfClass(Mob.class, current.getBoundingBox().inflate(96),
                    m -> PlayerPossession.isVessel(m) && !HerobrineInvasion.isMember(m)))
                mob.getPersistentData().putUUID("TrueHerobrineMaster", current.getUUID());
        }
        if (server.getTickCount() % 20 == 0 && (battle || !trials.isEmpty())) setDirty();
    }

    private void tickTrials(MinecraftServer server) {
        for (UUID id : new ArrayList<>(trials.keySet())) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null) { removeTrialBar(id); continue; } // Offline time never completes the trial.
            if (!inRealm(player) || !player.isAlive()) { trials.remove(id); removeTrialBar(id); setDirty(); continue; }
            if (player.isSpectator()) continue;
            if (server.getTickCount() % 100 == 0) pressureTrial(player);
            int remaining = trials.computeIfPresent(id, (key, ticks) -> ticks - 1);
            StyledBossBar bar = trialBars.computeIfAbsent(id, key -> HerobrineBossBars.realmTimer(text("purge", 60)));
            bar.addPlayer(player); bar.updateTimer(remaining, 1200); bar.setName(text("purge", (remaining + 19) / 20));
            if (remaining == 200 || remaining == 100 || remaining == 20) player.sendSystemMessage(text("purge_warning").withStyle(ChatFormatting.RED));
            if (remaining <= 0) {
                trials.remove(id); removeTrialBar(id); award(player, "beyond_false_peace"); openWindow(server); returnHome(player); setDirty();
            }
        }
    }
    private static void pressureTrial(ServerPlayer player) {
        ServerLevel realm = player.serverLevel();
        List<Mob> crowd = realm.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24),
                mob -> weakClone(mob) && mob.isAlive());
        crowd.stream().limit(8).forEach(mob -> mob.setTarget(player));
        if (crowd.size() >= 8) return;
        for (int i = 0; i < Math.min(2, 8 - crowd.size()); i++) {
            Mob clone = (realm.random.nextBoolean() ? HerobrineVesselsModEntities.LOW_HEROBRINE_CLONE.get()
                    : HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get()).create(realm);
            if (clone == null || !placeClone(realm, clone, player)) continue;
            clone.getPersistentData().putBoolean("VesselRealmResident", true);
            HerobrineUtil.equipLowCloneGear(clone, realm.random);
            clone.finalizeSpawn(realm, realm.getCurrentDifficultyAt(clone.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            clone.setTarget(player); realm.addFreshEntity(clone);
        }
    }
    private static boolean placeClone(ServerLevel realm, Mob clone, ServerPlayer target) {
        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = realm.random.nextDouble() * Math.PI * 2;
            BlockPos at = BlockPos.containing(target.getX() + Math.cos(angle) * 8, target.getY(), target.getZ() + Math.sin(angle) * 8);
            if (!realm.hasChunkAt(at) || !realm.getWorldBorder().isWithinBounds(at)) continue;
            at = realm.dimension() == VesselsRealm.KEY ? at.atY(VesselsRealm.FLOOR_Y)
                    : realm.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
            if (realm.isOutsideBuildHeight(at)
                    || !realm.isEmptyBlock(at) || !realm.isEmptyBlock(at.above())
                    || realm.getBlockState(at.below()).getCollisionShape(realm, at.below()).isEmpty()) continue;
            clone.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5);
            if (realm.noCollision(clone)) return true;
        }
        return false;
    }
    private void removeTrialBar(UUID id) { StyledBossBar bar = trialBars.remove(id); if (bar != null) bar.removeAllPlayers(); }

    public boolean spawnArrival(ServerLevel level, Vec3 at, float yaw, int warningTicks) {
        return spawnArrival(level, at, yaw, warningTicks, true);
    }
    public boolean spawnArrival(ServerLevel level, Vec3 at, float yaw, int warningTicks, boolean announceWarning) {
        if (isPeaceful(level) || !canSpawnGod()) return false;
        UUID id = UUID.randomUUID();
        godId = id;
        setDirty();
        if (HerobrineWorldEvents.queueArrival(level, id, at, yaw, warningTicks, !announceWarning)) return true;
        releaseArrival(id);
        return false;
    }

    public void releaseArrival(UUID id) {
        if (id.equals(godId)) { godId = null; setDirty(); }
    }

    public boolean cancelQueuedArrival(ServerLevel level) {
        return godId != null && HerobrineWorldEvents.pending(level, godId, HerobrineWorldEvents.ARRIVE)
                && WorldEventQueue.get(level).cancel(level, godId);
    }

    /** Ownership is retained on recalled NPCs; player sessions move through their existing cargo-safe transfer. */
    public static void recallFollowers(HerobrineEntity god) {
        if (!(god.level() instanceof ServerLevel source) || inRealm(god)) return;
        RealmProgression data = get(source.getServer()); ServerLevel realm = source.getServer().getLevel(VesselsRealm.KEY);
        if (realm == null) return;
        for (ServerLevel level : source.getServer().getAllLevels()) for (Entity entity : new ArrayList<>(com.google.common.collect.ImmutableList.copyOf(level.getAllEntities()))) {
            if (!(entity instanceof Mob mob) || inRealm(mob) || !mob.isAlive()) continue;
            CompoundTag tag = mob.getPersistentData();
            if (!(tag.hasUUID("TrueHerobrineMaster") && tag.getUUID("TrueHerobrineMaster").equals(god.getUUID()))
                    && !(tag.hasUUID("GodSupportOwner") && tag.getUUID("GodSupportOwner").equals(god.getUUID()))) continue;
            GodRecall.begin(mob, data.windowOpen());
        }
    }

    private void startBattle(MinecraftServer server) {
        ServerLevel realm = server.getLevel(VesselsRealm.KEY);
        if (realm == null || isPeaceful(realm) || realm.players().stream().noneMatch(this::fighter)) { pendingBattle = false; setDirty(); return; }
        HerobrineEntity boss = HerobrineVesselsModEntities.HEROBRINE.get().create(realm);
        if (boss == null) { pendingBattle = false; setDirty(); return; }
        prepareBattle(boss, null);
        for (Entity e : com.google.common.collect.ImmutableList.copyOf(realm.getAllEntities()))
            if (realmMob(e) && !PlayerPossession.isVessel(e)) retire(e);
        boss.moveTo(.5, VesselsRealm.FLOOR_Y + 8, .5);
        boss.beginRealmBattle();
        if (!realm.addFreshEntity(boss)) { battle = false; setDirty(); return; }
        for (ServerPlayer p : realm.players()) { participants.add(p.getUUID()); trials.remove(p.getUUID()); removeTrialBar(p.getUUID()); }
        setDirty();
    }
    private void prepareBattle(HerobrineEntity boss, ResourceLocation manualDimension) {
        manualBattleDimension = manualDimension;
        pendingBattle = false;
        battle = true;
        stage = 0;
        guardianKilled = godKilled = false;
        guardianId = null;
        encounterId = UUID.randomUUID();
        emptySince = 0;
        waveTicks = 1200;
        summonTicks = 0;
        boss.getPersistentData().putUUID(ENCOUNTER, encounterId);
        setDirty();
    }

    private boolean fighter(ServerPlayer player) { return player.isAlive() && !player.isCreative() && (!player.isSpectator() || PlayerPossession.isPossessed(player)); }
    private static boolean isPeaceful(ServerLevel level) {
        return level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL;
    }
    private boolean owned(Entity entity) { return encounterId != null && entity.getPersistentData().hasUUID(ENCOUNTER) && encounterId.equals(entity.getPersistentData().getUUID(ENCOUNTER)); }
    public float healthFloor(HerobrineEntity boss) { return stage == 6 ? guardianKilled ? 0 : 1 : boss.getMaxHealth() * (6 - stage) / 7F; }

    private void tickBattle(MinecraftServer server, HerobrineEntity boss) {
        if (godKilled) { // Older saves waited for surviving reinforcements after the cape dropped.
            victory(server);
            return;
        }
        boolean manual = manualBattleDimension != null;
        ServerLevel realm = manual ? server.getLevel(ResourceKey.create(Registries.DIMENSION, manualBattleDimension))
                : server.getLevel(VesselsRealm.KEY);
        if (realm == null || isPeaceful(realm)) {
            resetBattle(server);
            return;
        }
        List<ServerPlayer> fighters = realm.players().stream().filter(player ->
                manual ? player.isAlive() && !player.isSpectator() && (boss == null || player.distanceToSqr(boss) <= 128 * 128)
                        : fighter(player)).toList();
        if (fighters.isEmpty()) {
            if (emptySince == 0) emptySince = System.currentTimeMillis();
            // Dead/departed online participants are a wipe; only disconnected players get reconnect grace.
            boolean offline = participants.stream().anyMatch(id -> server.getPlayerList().getPlayer(id) == null);
            if ((!manual && !offline) || System.currentTimeMillis() - emptySince >= 60_000) resetBattle(server);
            return;
        }
        emptySince = 0; fighters.forEach(p -> participants.add(p.getUUID()));
        if (boss == null) return;
        List<ServerPlayer> viewers = manual ? fighters : realm.players();
        for (ServerPlayer player : viewers) waves.addPlayer(player);
        for (ServerPlayer player : new ArrayList<>(waves.getPlayers())) if (!viewers.contains(player)) waves.removePlayer(player);
        waves.setName(text("reinforcements", Math.max(0, (waveTicks + 19) / 20))); waves.updateTimer(waveTicks, 1200);
        if (!boss.isAlive()) { waves.setVisible(false); return; }
        settleGuardian(realm);
        if (guardianKilled && stage < 6 && boss.getHealth() <= healthFloor(boss) + .01F) {
            stage++; guardianKilled = false; guardianId = null; summonTicks = 0; setDirty();
        }
        if (guardianId == null && !guardianKilled) {
            if (summonTicks == 0) {
                if (!boss.isSustainedCasting()) {
                    boss.beginEliteSummon();
                    summonTicks = RigAnimationSpecs.get(RigAnimationId.HEROBRINE_GOD_SWING_HANDS).durationTicks() + 1;
                }
            } else if (--summonTicks == 0) spawnGuardian(realm, boss);
        }
        if (--waveTicks <= 0) { spawnWave(realm, fighters); waveTicks = 1200; setDirty(); }
    }

    private void spawnGuardian(ServerLevel realm, HerobrineEntity boss) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, ELITES[stage]));
        if (type == null || !(type.create(realm) instanceof HerobrineMob elite)) return;
        elite.moveTo(boss.getX(), Math.min(realm.getMaxBuildHeight() - 4, boss.getY() + 1.5), boss.getZ(), boss.getYRot(), 0);
        elite.getPersistentData().putUUID(ENCOUNTER, encounterId);
        elite.getPersistentData().putInt("RealmGuardianDescent", 120);
        elite.finalizeSpawn(realm, realm.getCurrentDifficultyAt(elite.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
        elite.moveTo(boss.getX(), Math.min(realm.getMaxBuildHeight() - 4, boss.getY() + 1.5), boss.getZ(), boss.getYRot(), 0);
        elite.setYBodyRot(boss.getYRot()); elite.setYHeadRot(boss.getYRot());
        elite.setRenderPortal(false); elite.enterRealmSecondForm();
        elite.setNeverRecall(true); elite.setInitialSpawn(false); elite.setNoAi(true); elite.setNoGravity(false);
        elite.setPersistenceRequired(); elite.setTarget(realm.players().stream().filter(p -> !p.isSpectator() && fighter(p)).findFirst().orElse(null));
        elite.beginRealmActivation();
        if (realm.addFreshEntity(elite)) { guardianId = elite.getUUID(); announce(realm.getServer(), "stage", stage + 1, elite.getDisplayName()); setDirty(); }
    }
    private void settleGuardian(ServerLevel realm) {
        if (guardianId == null || !(realm.getEntity(guardianId) instanceof HerobrineMob elite)) return;
        if (elite.isRealmActivation()) return;
        int remaining = elite.getPersistentData().getInt("RealmGuardianDescent");
        if (remaining <= 0 || !elite.isAlive()) return;
        double before = elite.getY();
        // Null intentionally ignores gravity in legacy combat. Explicit descent also lets him land.
        elite.move(MoverType.SELF, new Vec3(0, -.4, 0));
        elite.setDeltaMovement(Vec3.ZERO); elite.fallDistance = 0;
        if (--remaining == 0 || elite.onGround() || Math.abs(elite.getY() - before) < .001) {
            elite.getPersistentData().remove("RealmGuardianDescent"); elite.setNoAi(false);
        } else elite.getPersistentData().putInt("RealmGuardianDescent", remaining);
    }
    private void spawnWave(ServerLevel realm, List<ServerPlayer> fighters) {
        long alive = com.google.common.collect.Streams.stream(realm.getAllEntities()).filter(e -> owned(e) && e.isAlive() && (e instanceof LowHerobrineCloneEntity || e instanceof LowShadowHerobrineCloneEntity)).count();
        ServerPlayer target = fighters.stream().filter(player -> !player.isSpectator()).findFirst().orElse(null);
        if (target == null) return;
        for (int i = 0; i < Math.min(3, 6 - alive); i++) {
            Mob clone = (realm.random.nextBoolean() ? HerobrineVesselsModEntities.LOW_HEROBRINE_CLONE.get() : HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get()).create(realm);
            if (clone == null) continue;
            if (!placeClone(realm, clone, target)) continue;
            clone.getPersistentData().putUUID(ENCOUNTER, encounterId); HerobrineUtil.equipLowCloneGear(clone, realm.random);
            clone.finalizeSpawn(realm, realm.getCurrentDifficultyAt(clone.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            clone.setTarget(target); clone.setPersistenceRequired(); realm.addFreshEntity(clone);
        }
    }
    public void onGodDefeated(HerobrineEntity god) {
        if (!battle || !owned(god)) return;
        // The body completes its dissolution and cape drop independently of the encounter.
        god.getPersistentData().remove(ENCOUNTER);
        victory(god.getServer());
    }
    private void finishManualBattle(MinecraftServer server) {
        clearEncounter(server);
        battle = false;
        stage = 0;
        guardianKilled = godKilled = false;
        guardianId = godId = encounterId = null;
        manualBattleDimension = null;
        emptySince = 0;
        summonTicks = 0;
        participants.clear();
        setDirty();
    }

    private void resetBattle(MinecraftServer server) {
        if (manualBattleDimension != null) { finishManualBattle(server); return; }
        HerobrineEntity boss = god(server); if (boss != null) boss.resetRealmHealth();
        clearEncounter(server); battle = false; pendingBattle = false; stage = 0; guardianKilled = godKilled = false;
        guardianId = null; godId = null; encounterId = null; emptySince = 0; summonTicks = 0; participants.clear();
        VesselsRealmPopulation.reset(server.getLevel(VesselsRealm.KEY));
        nextArrivalAt = System.currentTimeMillis() + arrivalInterval(); setDirty(); announce(server, "fight_failed");
    }
    private void clearEncounter(MinecraftServer server) {
        waves.removeAllPlayers(); waves.setVisible(true);
        for (ServerLevel level : server.getAllLevels()) for (Entity e : com.google.common.collect.ImmutableList.copyOf(level.getAllEntities()))
            if (owned(e) && !PlayerPossession.isVessel(e)) retire(e);
    }
    private static void retire(Entity entity) { if (entity instanceof HerobrineEntity god) god.discardEvent(); else entity.discard(); }
    private void victory(MinecraftServer server) {
        defeated = true; vulnerableUntil = 0; nextArrivalAt = 0; battle = false; pendingBattle = false;
        ServerLevel realm = server.getLevel(VesselsRealm.KEY);
        if (realm != null) for (ServerPlayer p : new ArrayList<>(realm.players())) {
            award(p, "herobrine_godslayer");
        }
        for (UUID id : participants) {
            ServerPlayer fighter = server.getPlayerList().getPlayer(id);
            if (fighter != null && !inRealm(fighter)) award(fighter, "herobrine_godslayer");
        }
        // getAllEntities() only visits tracked sections. An inactive loaded chunk can
        // become visible again without firing EntityJoinLevelEvent a second time.
        List<Entity> followers = new ArrayList<>();
        Map<UUID, Mob> vessels = new HashMap<>();
        for (ServerLevel level : server.getAllLevels()) {
            var manager = ((ServerLevelEntitiesAccessor) level).herobrineVessels$entityManager();
            var sections = ((EntitySectionsAccessor) manager).herobrineVessels$sections();
            for (long chunk : sections.getAllChunksWithExistingSections()) {
                sections.getExistingSectionsInChunk(chunk).flatMap(section -> section.getEntities()).forEach(entity -> {
                    if (entity instanceof Mob vessel && PlayerPossession.isVessel(vessel)) vessels.put(vessel.getUUID(), vessel);
                    if (owned(entity) || isDefeatedFollower(entity)) followers.add(entity);
                });
            }
            HerobrineInvasion.finishWithin(level, 1);
        }
        PlayerPossession.freeAllAfterVictory(server, vessels);
        for (UUID id : List.copyOf(trialBars.keySet())) removeTrialBar(id);
        trials.clear();
        manualBattleDimension = null;
        waves.removeAllPlayers(); waves.setVisible(true);
        setDirty();
        announce(server, "victory");
        ensureExitPortal(server);
        for (Entity e : followers) {
            if (e.isRemoved() || e instanceof HerobrineEntity god && god.isVictoryRemnant()) continue;
            if (e instanceof NullWeapon weapon && weapon.isCapeSummon()) continue;
            ((ServerLevel)e.level()).sendParticles(ParticleTypes.POOF, e.getX(), e.getY(.5), e.getZ(), 14, .35, .6, .35, .02);
            if (e instanceof HerobrineDragonEntity && e.getFirstPassenger() instanceof EndCrystal crystal)
                crystal.discard();
            if (e instanceof HerobrineEntity god) god.discardEvent();
            else e.remove(Entity.RemovalReason.KILLED);
        }
        guardianId = godId = encounterId = null;
        participants.clear();
    }

    private static boolean isDefeatedFollower(Entity entity) {
        return entity instanceof Mob && (HerobrineUtil.isHerobrineFaction(entity) || entity instanceof HerobrineWatcherEntity
                || entity instanceof HerobrineDragonEntity dragon && !dragon.isTame());
    }
    private static void ensureExitPortal(MinecraftServer server) {
        ServerLevel realm = server.getLevel(VesselsRealm.KEY);
        BlockPos center = new BlockPos(0, VesselsRealm.FLOOR_Y, 0);
        // Keep the exit across reloads without holding the realm's chunks in memory.
        if (realm == null || !realm.isPositionEntityTicking(center)) return;
        if (!realm.getEntitiesOfClass(PortalEntity.class, new AABB(center).inflate(3), PortalEntity::isRealmExit).isEmpty()) return;
        PortalEntity portal = HerobrineVesselsModEntities.PORTAL.get().create(realm);
        if (portal != null) {
            portal.setRealmExit(true);
            portal.moveTo(.5, VesselsRealm.FLOOR_Y, .5, 0, 0);
            realm.addFreshEntity(portal);
        }
    }

    private static void award(ServerPlayer player, String id) {
        var advancement = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, id));
        if (advancement != null) for (String criterion : player.getAdvancements().getOrStartProgress(advancement).getRemainingCriteria()) player.getAdvancements().award(advancement, criterion);
    }

    public static void returnHome(ServerPlayer player) {
        ServerLevel overworld = player.server.overworld(); BlockPos bed = player.getRespawnPosition();
        Vec3 at = null;
        if (bed != null && player.getRespawnDimension() == Level.OVERWORLD) {
            overworld.getChunkAt(bed);
            at = player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING).pos();
        }
        if (at == null) {
            BlockPos spawn = overworld.getSharedSpawnPos(); overworld.getChunkAt(spawn);
            at = Vec3.atBottomCenterOf(overworld.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn)).add(.0, .1, .0);
        }
        ALLOWED_TRANSFERS.add(player.getUUID());
        try { player.teleportTo(overworld, at.x, at.y, at.z, player.getYRot(), 0); player.fallDistance = 0; }
        finally { ALLOWED_TRANSFERS.remove(player.getUUID()); }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) public static void join(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        RealmProgression data = get(level.getServer()); Entity entity = event.getEntity();
        if (entity instanceof HerobrineEntity remnant && remnant.isVictoryRemnant()) return;
        if (data.defeated && isDefeatedFollower(entity) && !PlayerPossession.isVessel(entity)
                && !data.owned(entity) && !(entity instanceof HerobrineEntity god && god.requestsFightMode())
                && !(entity instanceof NullWeapon weapon && weapon.isCapeSummon())) { event.setCanceled(true); return; }
        if (data.battle && inRealm(entity) && (entity instanceof LowHerobrineCloneEntity || entity instanceof LowShadowHerobrineCloneEntity)
                && !data.owned(entity) && !PlayerPossession.isVessel(entity)) { event.setCanceled(true); return; }
        if (entity.getPersistentData().hasUUID(ENCOUNTER) && (!data.battle || !data.owned(entity))) { event.setCanceled(true); return; }
        if (entity instanceof HerobrineEntity god) {
            if (data.godId != null && !data.godId.equals(god.getUUID())) { event.setCanceled(true); return; }
            if (god.requestsFightMode()) {
                if (isPeaceful(level) || data.battleActive()) { event.setCanceled(true); return; }
                data.prepareBattle(god, level.dimension().location());
                god.beginRealmBattle();
            } else if (data.battle && !data.owned(god)) {
                event.setCanceled(true);
                return;
            }
            data.godId = god.getUUID();
            data.setDirty();
        }
        if (inRealm(entity) && entity instanceof NullWeapon weapon && !weapon.getMainHandItem().isEnchanted()
                && weapon.getOrbitOwner() instanceof NullEntity owner && owner.getState() == 1) {
            ItemStack tool = weapon.getMainHandItem();
            if (weapon instanceof NullSwordEntity) { EnchantmentUtil.enchant(tool, Enchantments.SHARPNESS, 5); EnchantmentUtil.enchant(tool, Enchantments.SWEEPING_EDGE, 5); }
            else if (weapon instanceof NullAxeEntity) { EnchantmentUtil.enchant(tool, Enchantments.SMITE, 5); EnchantmentUtil.enchant(tool, Enchantments.FIRE_ASPECT, 2); }
            else if (weapon instanceof NullPickaxeEntity) { EnchantmentUtil.enchant(tool, Enchantments.EFFICIENCY, 5); EnchantmentUtil.enchant(tool, Enchantments.UNBREAKING, 3); }
            else if (weapon instanceof NullShovelEntity) { EnchantmentUtil.enchant(tool, Enchantments.UNBREAKING, 5); EnchantmentUtil.enchant(tool, Enchantments.MENDING, 1); }
            else if (weapon instanceof NullHoeEntity) { EnchantmentUtil.enchant(tool, Enchantments.KNOCKBACK, 5); EnchantmentUtil.enchant(tool, Enchantments.EFFICIENCY, 1); }
        }
        if (realmMob(entity) && entity instanceof HerobrineMob mob) {
            mob.setNeverRecall(true);
            if (isElite(mob)) mob.enterRealmSecondForm();
        }
    }
    public static boolean isElite(Entity entity) {
        return entity instanceof SwordsmanHerobrineEntity || entity instanceof AegisHerobrineEntity || entity instanceof GlaiveHerobrineEntity
                || entity instanceof ReaperHerobrineEntity || entity instanceof SledgehammerHerobrineEntity || entity instanceof ShadowHerobrineEntity || entity instanceof NullEntity;
    }
    @SubscribeEvent public static void leave(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof HerobrineEntity god)) return;
        if (god.getRemovalReason() == Entity.RemovalReason.KILLED || god.getRemovalReason() == Entity.RemovalReason.DISCARDED) {
            RealmProgression data = get(level.getServer()); if (god.getUUID().equals(data.godId)) { data.godId = null; data.setDirty(); }
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST) public static void death(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity().level() instanceof ServerLevel level)) return;
        RealmProgression data = get(level.getServer()); LivingEntity entity = event.getEntity();
        if (entity.getUUID().equals(data.guardianId)) { data.guardianKilled = true; data.guardianId = null; data.setDirty(); }
        if (entity instanceof ServerPlayer player && inRealm(player)) {
            // Only the initial purge trial overrides vanilla inventory/XP death rules.
            // Snapshot this decision before removing the trial, for drops and respawn.
            boolean trialDeath = !data.defeated && data.trials.containsKey(player.getUUID());
            player.getPersistentData().putBoolean(TRIAL_DEATH, trialDeath);
            if (trialDeath) {
                player.getInventory().clearContent(); player.experienceLevel = 0; player.experienceProgress = 0; player.totalExperience = 0;
            }
            player.getPersistentData().putBoolean(REALM_DEATH, true); data.trials.remove(player.getUUID()); data.removeTrialBar(player.getUUID()); data.setDirty();
        }
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST) public static void drops(LivingDropsEvent event) {
        if (normalRealmDeath(event.getEntity()) || event.getEntity() instanceof Player
                && event.getEntity().getPersistentData().getBoolean(TRIAL_DEATH)) { event.getDrops().clear(); event.setCanceled(true); }
    }
    @SubscribeEvent public static void experience(LivingExperienceDropEvent event) { if (realmMob(event.getEntity())) event.setDroppedExperience(0); }
    @SubscribeEvent public static void clonePlayer(PlayerEvent.Clone event) {
        if (event.isWasDeath() && event.getOriginal().getPersistentData().getBoolean(REALM_DEATH)) {
            event.getEntity().getPersistentData().putBoolean(REALM_DEATH, true);
            event.getEntity().getPersistentData().putBoolean(TRIAL_DEATH, event.getOriginal().getPersistentData().getBoolean(TRIAL_DEATH));
        }
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getPersistentData().getBoolean(REALM_DEATH)) {
            if (player.getPersistentData().getBoolean(TRIAL_DEATH)) {
                player.getInventory().clearContent(); player.giveExperienceLevels(-player.experienceLevel); player.setExperiencePoints(0); player.totalExperience = 0;
            }
            player.getPersistentData().remove(REALM_DEATH); player.getPersistentData().remove(TRIAL_DEATH);
            returnHome(player);
        }
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        RealmProgression data = get(player.server);
        if (data.windowOpen() && !inRealm(player)) player.sendSystemMessage(text("window_remaining").withStyle(ChatFormatting.RED));
        if (data.defeated) PlayerPossession.restoreAfterVictory(player);
    }
    // Vanilla buckets bypass Forge's normal block-placement snapshots.
    @SubscribeEvent public static void emptyBucket(PlayerInteractEvent.RightClickBlock event) {
        if (inRealm(event.getEntity()) && event.getItemStack().getItem() instanceof net.minecraft.world.item.BucketItem
                && !event.getItemStack().is(Items.BUCKET)) event.setCanceled(true);
    }

    @SubscribeEvent public static void placement(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof Level level && level.dimension() == VesselsRealm.KEY && event.getEntity() instanceof Player) event.setCanceled(true);
    }
    @SubscribeEvent public static void travel(EntityTravelToDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && inRealm(player) && event.getDimension() != VesselsRealm.KEY
                && !player.isCreative() && !ALLOWED_TRANSFERS.contains(player.getUUID()) && player.isAlive()) event.setCanceled(true);
    }

    @SubscribeEvent public static void shrine(PlayerInteractEvent.RightClickBlock event) {
        Player user = event.getEntity();
        ItemStack tool = event.getItemStack();
        if (inRealm(user) || user.isSpectator() || !tool.is(HerobrineVesselsModItems.RITUAL_FLINT_AND_STEEL.get())) return;
        Level world = event.getLevel();
        BlockPos top = clickedShrine(world, event.getPos(), event.getFace());
        if (top == null) return;
        BlockPos flame = top.above();
        if (!user.mayUseItemAt(flame, Direction.UP, tool)) return;
        if (!(user instanceof ServerPlayer player)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        ServerLevel level = player.serverLevel();
        RealmProgression data = get(player.server); long now = System.currentTimeMillis();
        Vec3 center = Vec3.atBottomCenterOf(flame);
        ItemEntity offering = level.getEntitiesOfClass(ItemEntity.class, new AABB(flame).expandTowards(0, 1, 0),
                        item -> isShrineOffering(item) && item.blockPosition().atY(top.getY()).equals(top))
                .stream().min(Comparator.comparingDouble(item -> item.distanceToSqr(center))).orElse(null);
        if (data.defeated && offering == null) {
            player.displayClientMessage(text("ritual_needs_totem"), true);
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
        if (!level.mayInteract(player, top) || !level.mayInteract(player, flame)) return;
        if (isPeaceful(level)) {
            player.displayClientMessage(text("ritual_peaceful"), true);
            return;
        }
        if (data.battleActive()) { player.displayClientMessage(text("ritual_busy"), true); return; }
        if (data.shrineRitualId != null) {
            player.displayClientMessage(text("ritual_in_progress"), true);
            return;
        }
        if (now < data.ritualCooldown) {
            player.displayClientMessage(text("ritual_cooldown", (data.ritualCooldown - now + 999) / 1000), true);
            return;
        }
        UUID id = UUID.randomUUID();
        data.shrineRitualId = id;
        data.setDirty();
        if (!ShrineRitual.queue(player, id, top, event.getHand(), data.defeated ? offering : null)) data.releaseShrine(id);
    }

    boolean canRevealShrine(UUID id, ServerLevel level, boolean resurrection) {
        return id.equals(shrineRitualId) && defeated == resurrection && !battleActive() && !isPeaceful(level);
    }

    void releaseShrine(UUID id) {
        if (!id.equals(shrineRitualId)) return;
        shrineRitualId = null;
        setDirty();
    }

    boolean revealShrine(UUID id, ServerPlayer player, InteractionHand hand, BlockPos flame, float cameraYaw, ItemEntity offering) {
        ServerLevel level = player.serverLevel();
        Vec3 center = Vec3.atBottomCenterOf(flame);
        ItemStack tool = player.getItemInHand(hand);
        if (offering != null) {
            defeated = false;
            godId = null;
            if (!HerobrineWorldEvents.spawnShrineGod(level, id, center, cameraYaw)) {
                defeated = true;
                godId = null;
                setDirty();
                return false;
            }
            ItemStack remaining = offering.getItem().copyWithCount(offering.getItem().getCount() - 1);
            if (remaining.isEmpty()) offering.discard();
            else offering.setItem(remaining);
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, offering.getX(), offering.getY() + .25, offering.getZ(),
                    40, .22, .25, .22, .25);
            level.playSound(null, flame, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            VesselsRealmPopulation.reset(player.server.getLevel(VesselsRealm.KEY));
            openWindow(player.server, false);
            announce(player.server, "resurrected");
            award(player, "return_of_the_fallen_god");
        } else {
            EntityType<?> type = switch (player.getRandom().nextInt(3)) {
                case 0 -> HerobrineVesselsModEntities.HEROBRINE_CLONE.get();
                case 1 -> HerobrineVesselsModEntities.SHADOW_HEROBRINE_CLONE.get();
                default -> HerobrineVesselsModEntities.HEROBRINE_7.get();
            };
            if (!(type.create(level) instanceof HerobrineMob mob)) return false;
            mob.setUUID(id);
            mob.moveTo(center.x, center.y, center.z, cameraYaw, 0);
            mob.setInitialSpawn(false);
            ShrineIntro.prepare(mob);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            ShrineIntro.faceCamera(mob);
            if (!level.addFreshEntity(mob)) return false;
        }
        finishShrine(player, hand, tool, flame);
        return true;
    }

    private void finishShrine(ServerPlayer player, InteractionHand hand, ItemStack tool, BlockPos flame) {
        ServerLevel level = player.serverLevel();
        player.onEquippedItemBroken(tool.getItem(), LivingEntity.getSlotForHand(hand));
        tool.shrink(1);
        level.setBlockAndUpdate(flame, Blocks.FIRE.defaultBlockState());
        ritualCooldown = System.currentTimeMillis() + 60_000;
        setDirty();
        player.getInventory().setChanged(); player.containerMenu.broadcastChanges();
    }

    private static boolean isShrineOffering(ItemEntity item) {
        return item.isAlive() && item.getItem().is(AnnoyingLibModItems.ENCHANTED_TOTEM_OF_UNDYING.get());
    }

    static boolean isShrineOffering(ItemEntity item, BlockPos top) {
        return isShrineOffering(item) && item.blockPosition().atY(top.getY()).equals(top)
                && new AABB(top.above()).expandTowards(0, 1, 0).intersects(item.getBoundingBox());
    }

    public static boolean protectsShrineOffering(ItemEntity item) {
        return item.level().dimension() != VesselsRealm.KEY && isShrineOffering(item)
                && validShrine(item.level(), item.blockPosition().below());
    }

    public static BlockPos clickedShrine(Level level, BlockPos clicked, Direction face) {
        // The flame's outline can intercept the player's click on an already lit shrine.
        boolean clickedFire = level.getBlockState(clicked).is(Blocks.FIRE);
        if (!clickedFire && face != Direction.UP) return null;
        BlockPos top = clickedFire ? clicked.below() : clicked;
        return validShrine(level, top) ? top : null;
    }

    public static boolean validShrine(Level level, BlockPos top) {
        if (!level.getBlockState(top).is(Blocks.NETHERRACK)) return false;
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (!level.getBlockState(top.offset(x, -1, z)).is(Blocks.GOLD_BLOCK)) return false;
        for (Direction direction : Direction.Plane.HORIZONTAL) if (!level.getBlockState(top.relative(direction)).is(Blocks.REDSTONE_TORCH)) return false;
        return level.getBlockState(top.above()).isAir() || level.getBlockState(top.above()).is(Blocks.FIRE);
    }
}
