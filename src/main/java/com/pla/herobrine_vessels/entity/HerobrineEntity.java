package com.pla.herobrine_vessels.entity;

import org.jetbrains.annotations.Nullable;
import com.pla.annoyinglib.entity.EnchantedArrowEntity;
import com.pla.annoyinglib.speech.MobSpeech;
import com.pla.herobrine_vessels.util.HerobrineSpeech;
import com.pla.herobrine_vessels.util.ShrineIntro;
import com.pla.annoyinglib.clazz.AvGod;
import com.pla.annoyinglib.world.WorldEventQueue;
import com.pla.herobrine_vessels.spawnhandler.HerobrineWorldEvents;
import com.pla.annoyinglib.clazz.ForceTickEntity;
import com.pla.annoyinglib.rig.RigAbilityItemProvider;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.item.HerobrineCapeItem;
import net.minecraft.world.item.Item;
import com.pla.annoyinglib.clazz.AVNpc;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.annoyinglib.rig.RigCombatProfile;
import com.pla.annoyinglib.rig.RigCombatProfiles;
import com.pla.annoyinglib.rig.RigCombatStyle;
import com.pla.herobrine_vessels.util.GodExecution;
import com.pla.annoyinglib.compat.SmartNpc;
import com.pla.herobrine_vessels.network.ClientboundHerobrinePortalFx;
import net.minecraft.network.chat.Component;
import com.pla.annoyinglib.bossbar.StyledBossBar;
import com.pla.herobrine_vessels.util.HerobrineBossBars;
import net.neoforged.neoforge.network.PacketDistributor;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.util.CommonUtil;
import com.pla.annoyinglib.util.TeamUtil;
import com.pla.herobrine_vessels.compat.HerobrineSmartNpcCompat;
import com.pla.herobrine_vessels.config.HerobrineVesselsConfig;
import com.pla.herobrine_vessels.world.RealmProgression;
import net.minecraft.server.level.ServerPlayer;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.util.HerobrineTransformation;
import com.pla.herobrine_vessels.util.HerobrineUtil;
import com.pla.herobrine_vessels.util.GodAbilities;
import com.pla.herobrine_vessels.util.GodDeparture;
import com.pla.herobrine_vessels.world.RealmCinematicShots;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** The original Herobrine is a finite world event, not an ordinary killable vessel. */
public class HerobrineEntity extends AvGod implements RigAbilityItemProvider, ForceTickEntity {
    private static final EntityDataAccessor<Boolean> REALM_BOSS = SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DISSOLVE = SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> REWARD_ENTITY = SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SUSTAINED_ABILITY = SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> SUSTAINED_CAST_START = SynchedEntityData.defineId(HerobrineEntity.class, EntityDataSerializers.LONG);
    private static final int METEOR_RAIN = 1;
    private static final int BLACK_HOLE = 9;
    public static final int BLACK_HOLE_RELEASE_TICK = 13;
    private static final int DEPARTURE_CUBE_START = 26;
    private static final int DEPARTURE_LAYER_INTERVAL = 5;
    private static final int DEPARTURE_HIDE_TICK = DEPARTURE_CUBE_START + 3 * DEPARTURE_LAYER_INTERVAL;
    public static final int DEATH_DURATION = 200;
    public static final int DEATH_SCENE_TICKS = DEATH_DURATION + HerobrineCapeItem.REVEAL_TICKS + 60;
    private boolean capeDropped, victoryTriggered;
    private UUID rewardUuid;
    public boolean isVictoryRemnant() { return victoryTriggered && isRealmBoss() && isDeadOrDying(); }
    public int dissolutionTicks() { return entityData.get(DISSOLVE); }
    public int rewardEntityId() { return entityData.get(REWARD_ENTITY); }
    private int eventAge;
    private int departureTicks;
    private boolean obsidianDeparture;
    private int abilityIndex;
    private Vec3 anchor;
    private Vec3 flightDestination;
    private double flightSpeed;
    private int flightTicks, flightMode, castTicks, pendingAbility;
    private RigAnimationId flightAnimation;
    private boolean initialized, finalRemoval, realmBoss, quietArrival;
    private boolean fightModeRequested;
    private int eliteSummonTicks;
    private UUID victimId;
    private boolean arrivalTimerBound;
    private long eventDeadline;
    private int eventDuration, meteorsRemaining, legacyWarningTicks = 600;
    private Vec3 meteorTarget;
    private boolean sustainedCastReleased;
    private final Map<UUID, Long> sustainedEffects = new HashMap<>();
    // Server choreography: 0 airborne, 1 descending to a safe surface, 2 walking.
    private int groundMode, movementTicks = 180, retreatCooldown;
    private Vec3 landingPosition;
    private boolean groundRunning;
    private int castDuration, castTrigger, takeoffTicks, groundAttackTicks, combo;
    private RigAnimationId previousGroundAttack;
    private Item groundAbilityItem;

    @Override public Item getRigAbilityItem() {
        return groundAbilityItem == null ? getMainHandItem().getItem() : groundAbilityItem;
    }

    private void chooseGroundAbility() {
        groundAbilityItem = switch (random.nextInt(3)) {
            case 0 -> HerobrineVesselsModItems.OBSIDIAN_WEAPON.get();
            case 1 -> HerobrineVesselsModItems.SHADOW_OBSIDIAN_WEAPON.get();
            default -> HerobrineVesselsModItems.SHADOW_OBSIDIAN_PILLAR.get();
        };
    }
    private final StyledBossBar eventBar = HerobrineBossBars.god();

    public HerobrineEntity(EntityType<? extends HerobrineEntity> type, Level level) {
        super(type, level);
        setNoAi(true);
        setNoGravity(true);
        setInvulnerable(true);
        setInvisible(true);
        initialized = true;
    }

    @Override protected void registerGoals() { /* Event choreography owns flight and targeting. */ }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, -1);
        builder.define(REALM_BOSS, false);
        builder.define(DISSOLVE, 0);
        builder.define(REWARD_ENTITY, -1);
        builder.define(SUSTAINED_ABILITY, -1);
        builder.define(SUSTAINED_CAST_START, -1L);
    }

    public boolean isSustainedCasting() { return entityData.get(SUSTAINED_ABILITY) >= 0; }

    public RigAnimationId sustainedCastAnimation() {
        return entityData.get(SUSTAINED_ABILITY) == BLACK_HOLE ? RigAnimationId.CAST_BACK : RigAnimationId.CAST_TOP;
    }

    public int sustainedCastAge() {
        return (int)Math.max(0, level().getGameTime() - entityData.get(SUSTAINED_CAST_START));
    }
    public int phase() { return entityData.get(PHASE); }
    // Only the synchronized closed-cube phase hides the departing God.
    @Override public boolean isInvisible() {
        return phase() < 0 || dissolutionTicks() >= DEATH_DURATION || phase() == 3;
    }
    public static AttributeSupplier.Builder createAttributes() {
        return AvGod.createAttributes().add(Attributes.MAX_HEALTH, 1000).add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    public boolean isRealmBoss() { return realmBoss || entityData.get(REALM_BOSS); }
    public boolean requestsFightMode() { return fightModeRequested; }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        SpawnGroupData group) {
        if (reason == MobSpawnType.SPAWN_EGG || reason == MobSpawnType.DISPENSER) fightModeRequested = true;
        return super.finalizeSpawn(level, difficulty, reason, group);
    }

    public void beginRealmBattle() {
        fightModeRequested = false;
        realmBoss = true; entityData.set(REALM_BOSS, true); anchor = position(); eventAge = 81; eventDeadline = Long.MAX_VALUE;
        entityData.set(PHASE, 1); setInvisible(false); setInvulnerable(false); noPhysics = false;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(HerobrineVesselsConfig.REALM_GOD_HEALTH.get());
        super.setHealth(getMaxHealth()); TeamUtil.addOrJoinTeam(this, "herobrine");
    }
    public void beginEliteSummon() {
        GodExecution.release(this); castTicks = 0; groundAttackTicks = 0; takeoffTicks = 0;
        eliteSummonTicks = RigAnimationSpecs.get(RigAnimationId.HEROBRINE_GOD_SWING_HANDS).durationTicks();
        RigAnimationController.play(this, RigAnimationId.HEROBRINE_GOD_SWING_HANDS); flightAnimation = null;
    }
    public void resetRealmHealth() { super.setHealth(getMaxHealth()); deathTime = 0; }
    public void discardEvent() { finalRemoval = true; if (level() instanceof ServerLevel level) GodAbilities.dismiss(level, this); remove(RemovalReason.DISCARDED); }

    public void beginArrival() {
        beginArrival(false);
    }

    public void beginArrival(boolean shrine) {
        if (!(level() instanceof ServerLevel level)) return;
        TeamUtil.addOrJoinTeam(this, "herobrine");
        if (anchor == null) anchor = position();
        noPhysics = !shrine;
        if (shrine) ShrineIntro.prepare(this);
        else setPos(anchor.x, anchor.y - getBbHeight() - 0.25, anchor.z);
        setDeltaMovement(Vec3.ZERO);
        entityData.set(PHASE, 0);
        setInvisible(false);
        yBodyRot = yBodyRotO = getYRot();
        yHeadRot = yHeadRotO = getYRot();
        eventAge = 0;
        // Configuration uses minutes; retain the existing whole-second duration roll.
        int min = (int)Math.round(Math.min(HerobrineVesselsConfig.GOD_EVENT_MIN_MINUTES.get(), HerobrineVesselsConfig.GOD_EVENT_MAX_MINUTES.get()) * 60);
        int max = (int)Math.round(Math.max(HerobrineVesselsConfig.GOD_EVENT_MIN_MINUTES.get(), HerobrineVesselsConfig.GOD_EVENT_MAX_MINUTES.get()) * 60);
        eventDuration = (min + random.nextInt(max - min + 1)) * 20;
        eventDeadline = level.getGameTime() + eventDuration;
    }

    /** Rebind an active saved entity once, including worlds saved before the shared queue. */
    public void bindArrivalTimer(ServerLevel level) {
        if (arrivalTimerBound || realmBoss || phase() < 0 || phase() >= 2) return;
        arrivalTimerBound = true;
        WorldEventQueue queue = WorldEventQueue.get(level);
        var entry = queue.find(getUUID());
        if (entry != null && entry.active()) { eventDeadline = entry.deadline(); return; }
        long remaining = eventDeadline - level.getGameTime();
        if (remaining <= 0) endArrival();
        else queue.activate(level, HerobrineWorldEvents.ARRIVE, getUUID(), remaining, new CompoundTag());
    }

    public void setArrivalDeadline(long deadline) { eventDeadline = deadline; }
    public void endArrival() { beginWithdrawal(true); }

    public void finishWithin(int ticks) {
        if (!(level() instanceof ServerLevel level)) return;
        if (phase() < 0) {
            finalRemoval = true;
            remove(RemovalReason.DISCARDED);
        } else if (!realmBoss && phase() < 2) {
            bindArrivalTimer(level);
            WorldEventQueue.get(level).finishWithin(level, getUUID(), ticks);
        }
    }

    private void updateBar(ServerLevel level) {
        if (realmBoss) {
            eventBar.setStyle(HerobrineBossBars.BATTLE);
            eventBar.updateHealth(getHealth(), getMaxHealth());
            eventBar.setSubtitle(Component.empty());
            for (ServerPlayer player : level.players()) eventBar.addPlayer(player);
            for (ServerPlayer player : java.util.List.copyOf(eventBar.getPlayers())) if (player.serverLevel() != level) eventBar.removePlayer(player);
            return;
        }
        long remaining = Math.max(0, eventDeadline - level.getGameTime());
        eventBar.setStyle(HerobrineBossBars.ARRIVAL);
        eventBar.updateTimer(remaining, eventDuration);
        long seconds = (remaining + 19) / 20;
        eventBar.setSubtitle(Component.translatable("event.herobrine_vessels.god.remaining", String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)));
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && (player.distanceToSqr(this) <= 96 * 96 || anchor != null && player.distanceToSqr(anchor) <= 96 * 96)) eventBar.addPlayer(player);
            else eventBar.removePlayer(player);
        }
        for (ServerPlayer player : java.util.List.copyOf(eventBar.getPlayers()))
            if (player.serverLevel() != level || !level.players().contains(player)) eventBar.removePlayer(player);
    }

    @Override public void checkDespawn() {
        // Realm battles already reset through RealmProgression on Peaceful.
        if (!realmBoss && level().getDifficulty() == Difficulty.PEACEFUL) {
            discardEvent();
            return;
        }
        super.checkDespawn();
    }

    @Override public void tick() {
        if (level().isClientSide) realmBoss = entityData.get(REALM_BOSS);
        if (!realmBoss && !level().isClientSide && initialized && (!Float.isFinite(getHealth()) || getHealth() <= 0)) {
            beginWithdrawal();
            super.setHealth(getMaxHealth());
            deathTime = 0;
        }
        super.tick();
        setNoGravity(true);
        fallDistance = 0;
        if (!(level() instanceof ServerLevel level) || isRemoved()) return;
        if (realmBoss && !isAlive()) return;
        if (anchor == null) anchor = position();
        if (phase() < 0) {
            // A legacy pending save or a direct /summon enters the same event queue.
            Vec3 entrance = anchor;
            float yaw = getYRot();
            finalRemoval = true;
            remove(RemovalReason.DISCARDED);
            RealmProgression.get(level.getServer()).spawnArrival(level, entrance, yaw, legacyWarningTicks, !quietArrival);
            return;
        }
        if (phase() >= 2) {
            eventBar.removeAllPlayers();
            setDeltaMovement(Vec3.ZERO);
            ++departureTicks;
            if (obsidianDeparture) {
                noPhysics = true;
                int cubeTicks = departureTicks - DEPARTURE_CUBE_START;
                if (cubeTicks >= 0 && departureTicks < DEPARTURE_HIDE_TICK && cubeTicks % DEPARTURE_LAYER_INTERVAL == 0) {
                    placeObsidianLayer(level, blockPosition().above(cubeTicks / DEPARTURE_LAYER_INTERVAL));
                }
                if (departureTicks == DEPARTURE_HIDE_TICK) {
                    entityData.set(PHASE, 3);
                    setInvisible(true);
                    GodAbilities.dismiss(level, this);
                }
                if (departureTicks >= 53 && departureTicks < 90) GodDeparture.corruptSurface(level, this, departureTicks);
                if (departureTicks == 70) RealmProgression.recallFollowers(this);
            }
            if (departureTicks >= (obsidianDeparture ? 90 : 20)) { finalRemoval = true; super.remove(RemovalReason.DISCARDED); }
            return;
        }
        if (!realmBoss) super.setHealth(getMaxHealth());
        if (retreatCooldown > 0) retreatCooldown--;
        if (realmBoss || tickCount == 1 || level.getGameTime() % 20 == 0) updateBar(level);
        if (!realmBoss && !arrivalTimerBound) bindArrivalTimer(level);
        if (phase() >= 2) return;
        if (ShrineIntro.pending(this)) {
            if (ShrineIntro.tick(this)) {
                ShrineIntro.faceCamera(this);
                return;
            }
            entityData.set(PHASE, 1);
            eventAge = HerobrineSpeech.ASCENT_TICKS;
        }
        if (eliteSummonTicks > 0) { --eliteSummonTicks; setDeltaMovement(Vec3.ZERO); return; }
        eventAge++;
        if (eventAge == 10) {
            PacketDistributor.sendToPlayersTrackingEntity(this, new ClientboundHerobrinePortalFx(anchor.add(0, 0.02, 0)));
        }
        if (eventAge == 36) {
            // Start the arm swing as his body clears the portal, not while buried.
            // Keep the authored arm swing while the event controls the ascent;
            // held playback does not run escape-pillar hooks or add a second rise.
            RigAnimationController.playHeldPose(this, RigAnimationId.HEROBRINE_GOD_INIT);
        }
        if (eventAge <= HerobrineSpeech.ASCENT_TICKS) {
            noPhysics = true;
            setDeltaMovement(Vec3.ZERO);
            yBodyRot = getYRot();
            yHeadRot = getYRot();
            if (eventAge > 20) {
                double t = (eventAge - 20.0) / (HerobrineSpeech.ASCENT_TICKS - 20);
                double depth = getBbHeight() + 0.25;
                double desiredY = anchor.y - depth + (depth + 9) * t * t * (3 - 2 * t);
                move(MoverType.SELF, new Vec3(0, desiredY - getY(), 0));
            }
            if (eventAge == HerobrineSpeech.ASCENT_TICKS) {
                noPhysics = false;
                entityData.set(PHASE, 1);
            }
            return;
        }
        if (!realmBoss && eventAge <= HerobrineSpeech.INTRO_TICKS) {
            ShrineIntro.faceCamera(this);
            setDeltaMovement(Vec3.ZERO);
            if (eventAge == HerobrineSpeech.ASCENT_TICKS + 1) {
                RigAnimationController.stop(this, RigAnimationId.HEROBRINE_GOD_INIT);
                RigAnimationController.play(this, RigAnimationId.HEROBRINE_GOD_TALKING);
                HerobrineSpeech.arrival(this);
            }
            return;
        }
        if (eventAge == HerobrineSpeech.INTRO_TICKS + 1) ShrineIntro.releaseFacing(this);
        if (eventAge % 20 == 0 && castTicks == 0 && groundAttackTicks == 0 && !isSustainedCasting()) selectVictim(level);
        LivingEntity victim = victimId == null ? null : level.getEntity(victimId) instanceof LivingEntity living ? living : null;
        if (victim != null && !validVictim(victim)) victim = null;
        setTarget(victim);
        if (isSustainedCasting()) {
            tickSustainedCast(level, victim);
            return;
        }
        if (takeoffTicks > 0) {
            move(MoverType.SELF, new Vec3(0, .16, 0));
            setDeltaMovement(Vec3.ZERO);
            if (--takeoffTicks == 0) { RigAnimationController.stop(this, RigAnimationId.HEROBRINE_GOD_INIT); flightAnimation = null; }
            return;
        }
        if (castTicks > 0) {
            if (victim != null) face(victim);
            int elapsed = castDuration - --castTicks;
            if (elapsed == castTrigger && victim != null) performAbility(level, victim, pendingAbility);
            setDeltaMovement(Vec3.ZERO);
            if (castTicks == 0) { GodExecution.release(this); flightAnimation = null; }
            return;
        }
        if (groundAttackTicks > 0) { if (victim != null) face(victim); --groundAttackTicks; return; }
        if (victim != null) face(victim);
        if (victim == null) {
            if (groundMode != 0) resumeFlight();
            fly(level, anchor);
        } else moveAround(level, victim.position());
        if (takeoffTicks > 0 || victim == null) return;
        face(victim);
        if (eventAge % 120 == 0) {
            int ability = Math.floorMod(abilityIndex++, 15);
            // The neck grab is a close grounded execution, never a touch-possession roll.
            if (ability == 3 && (groundMode != 2 || distanceToSqr(victim) > 9)) ability = 8;
            beginCast(level, victim, ability);
        } else if (groundMode == 2 && distanceToSqr(victim) <= 10 && eventAge % 8 == 0) {
            if (random.nextInt(5) == 0 && distanceToSqr(victim) <= 9) beginCast(level, victim, 3);
            else {
                RigCombatProfile profile = RigCombatProfiles.getProfile(RigCombatStyle.OBSIDIAN_WEAPON);
                RigAnimationId attack = profile.pickInterrupt(random, previousGroundAttack);
                if (attack == null) attack = profile.normalAt(combo++);
                previousGroundAttack = attack;
                chooseGroundAbility();
                RigAnimationController.play(this, RigAnimationSpecs.get(attack), victim);
                groundAttackTicks = RigAnimationSpecs.get(attack).durationTicks() + 4;
                flightAnimation = null;
            }
        }
    }

    private void beginCast(ServerLevel level, LivingEntity victim, int ability) {
        if (isSustainedCasting()) return;
        if (realmBoss && ability == 10) ability = 5;
        if (ability == 3 && (groundMode != 2 || !GodExecution.begin(this, victim))) return;
        groundAbilityItem = null;
        if (ability == METEOR_RAIN || ability == BLACK_HOLE) {
            entityData.set(SUSTAINED_ABILITY, ability);
            entityData.set(SUSTAINED_CAST_START, level.getGameTime());
            sustainedCastReleased = false;
            flightAnimation = null;
            setDeltaMovement(Vec3.ZERO);
            RigAnimationController.beginChoreographyPose(this, sustainedCastAnimation(), Integer.MAX_VALUE);
            return;
        }
        pendingAbility = ability;
        if (ability == 4) teleportBehind(level, victim);
        RigAnimationId gesture = switch (ability) {
            case 7, 8, 14 -> RigAnimationId.HEROBRINE_GOD_SWING_HANDS;
            case 3 -> RigAnimationId.GOD_STRANGE_ABILITY;
            case 0, 2, 6, 10, 13 -> RigAnimationId.POINT_LEFT_HAND_MIDDLE;
            case 5, 11 -> RigAnimationId.POINT_LEFT_HAND_UP;
            default -> RigAnimationId.POINT_LEFT_HAND_TOWARD;
        };
        RigAnimationController.play(this, gesture);
        flightAnimation = null;
        castDuration = castTicks = RigAnimationSpecs.get(gesture).durationTicks();
        castTrigger = ability == 3 || ability == 8 || ability == 7 || ability == 14 ? -1 : 5;
        if (ability == 8) GodAbilities.weapons(level, this, victim);
        if (ability == 7 || ability == 14) GodAbilities.handObsidian(level, this, victim, ability == 7 ? 0 : 1, castDuration);
    }

    private void tickSustainedCast(ServerLevel level, LivingEntity victim) {
        if (!RigAnimationController.hasChoreographyPose(this)) {
            RigAnimationController.beginChoreographyPose(this, sustainedCastAnimation(), Integer.MAX_VALUE);
        }
        setDeltaMovement(Vec3.ZERO);
        if (!sustainedCastReleased) {
            if (victim != null) face(victim);
            int ability = entityData.get(SUSTAINED_ABILITY);
            int windup = ability == BLACK_HOLE ? BLACK_HOLE_RELEASE_TICK
                    : RigAnimationSpecs.get(RigAnimationId.HEROBRINE_GOD_SWING_HANDS).durationTicks();
            if (sustainedCastAge() < windup) return;
            if (victim != null) performAbility(level, victim, ability);
            sustainedCastReleased = true;
        }
        sustainedEffects.values().removeIf(expiry -> expiry <= level.getGameTime());
        tickMeteorRain(level);
        if (meteorsRemaining == 0 && sustainedEffects.isEmpty()) endSustainedCast();
    }

    private void endSustainedCast() {
        if (!isSustainedCasting()) return;
        RigAnimationController.endChoreographyPose(this);
        entityData.set(SUSTAINED_ABILITY, -1);
        entityData.set(SUSTAINED_CAST_START, -1L);
        sustainedCastReleased = false;
        sustainedEffects.clear();
        meteorTarget = null;
        meteorsRemaining = 0;
    }

    public void trackCastEffect(Entity effect, int lifetime) {
        long expiry = level().getGameTime() + lifetime;
        effect.getPersistentData().putLong(GodAbilities.CAST_EFFECT_EXPIRY, expiry);
        sustainedEffects.put(effect.getUUID(), expiry);
    }

    public void finishCastEffect(UUID effect) {
        sustainedEffects.remove(effect);
    }

    private void face(LivingEntity victim) {
        Vec3 gaze = victim.getEyePosition().subtract(getEyePosition());
        setYRot((float)Math.toDegrees(Math.atan2(-gaze.x, gaze.z)));
        setYHeadRot(getYRot());
        yBodyRot = getYRot();
        setXRot((float)-Math.toDegrees(Math.atan2(gaze.y, gaze.horizontalDistance())));
    }

    private void fly(ServerLevel level, Vec3 focus) {
        if (--flightTicks <= 0 || flightDestination == null || distanceToSqr(flightDestination) < 1) {
            flightTicks = 60 + random.nextInt(81);
            flightMode = random.nextInt(3);
            double angle = random.nextDouble() * Math.PI * 2;
            double altitude = getY() - focus.y > 10 ? 1.5 + random.nextDouble() * 3 : 14 + random.nextDouble() * 14;
            Vec3 desired = focus.add(Math.cos(angle) * (5 + random.nextDouble()*7), altitude,
                    Math.sin(angle) * (5 + random.nextDouble()*7));
            if (level.hasChunkAt(BlockPos.containing(desired))) {
                int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(desired.x), Mth.floor(desired.z));
                flightDestination = new Vec3(desired.x, Math.min(level.getMaxBuildHeight()-4, Math.max(desired.y, ground+2)), desired.z);
            } else flightDestination = position();
        }
        double targetSpeed = flightMode == 0 ? 0 : flightMode == 1 ? 0.18 : 0.95;
        flightSpeed += (targetSpeed-flightSpeed)*0.12;
        Vec3 delta = flightDestination.subtract(position());
        Vec3 before = position();
        if (delta.lengthSqr() > 0.01) move(MoverType.SELF, delta.normalize().scale(Math.min(flightSpeed,delta.length())));
        Vec3 travel = position().subtract(before);
        setDeltaMovement(Vec3.ZERO);
        RigAnimationId animation = travel.lengthSqr() < 0.035 * 0.035 ? RigAnimationId.GOD_IDLE
                : travel.lengthSqr() < 0.2 * 0.2 ? RigAnimationId.NULL_WALK : RigAnimationId.NULL_RUN;
        playMovement(animation);
    }

    private void playMovement(RigAnimationId animation) {
        if (animation != flightAnimation) {
            RigAnimationController.playHeldPose(this, animation);
            flightAnimation = animation;
        }
    }

    private void moveAround(ServerLevel level, Vec3 focus) {
        if (groundMode == 0) {
            if (--movementTicks <= 0) {
                movementTicks = 160 + random.nextInt(161);
                if (random.nextFloat() < .65F) chooseLanding(level, focus);
            }
            if (groundMode == 0) { fly(level, focus); return; }
        }
        if (groundMode == 1) {
            if (landingPosition == null || !canStandAt(level, landingPosition) || --movementTicks <= 0) {
                resumeFlight(); return;
            }
            Vec3 delta = landingPosition.subtract(position());
            if (delta.lengthSqr() < .04) {
                setPos(landingPosition.x, landingPosition.y, landingPosition.z);
                groundMode = 2; movementTicks = 160 + random.nextInt(181);
                groundRunning = random.nextBoolean();
                setOnGround(true); playMovement(RigAnimationId.IDLE);
            } else {
                Vec3 before = position();
                move(MoverType.SELF, delta.normalize().scale(Math.min(.55, delta.length())));
                setDeltaMovement(Vec3.ZERO);
                playMovement(RigAnimationId.NULL_RUN);
                if (position().distanceToSqr(before) < .0001) resumeFlight();
            }
            return;
        }
        if (--movementTicks <= 0 || !canStandAt(level, position())) { resumeFlight(); return; }
        Vec3 toward = focus.subtract(position()).multiply(1, 0, 1);
        Vec3 travel = Vec3.ZERO;
        if (toward.lengthSqr() > 1.65 * 1.65) {
            double speed = groundRunning && toward.lengthSqr() > 36 ? .26 : .11;
            Vec3 step = toward.normalize().scale(speed);
            Vec3 candidate = position().add(step);
            // Do not walk off ledges, into fluids, or through walls.
            if (canStandAt(level, candidate)) {
                Vec3 before = position();
                move(MoverType.SELF, step.add(0, -.08, 0));
                travel = position().subtract(before);
                setYRot((float)Math.toDegrees(Math.atan2(-step.x, step.z)));
                yBodyRot = getYRot();
            }
        }
        setDeltaMovement(Vec3.ZERO); setOnGround(true);
        playMovement(travel.horizontalDistanceSqr() < .001 ? RigAnimationId.IDLE
                : travel.horizontalDistanceSqr() > .04 ? RigAnimationId.RUN : RigAnimationId.WALK);
    }

    private boolean canStandAt(ServerLevel level, Vec3 at) {
        BlockPos feet = BlockPos.containing(at);
        if (!level.hasChunkAt(feet) || !level.getWorldBorder().isWithinBounds(feet)
                || !level.getFluidState(feet).isEmpty() || !level.getFluidState(feet.below()).isEmpty()) return false;
        AABB body = getBoundingBox().move(at.subtract(position()));
        return level.noCollision(this, body.deflate(.001)) && !level.noCollision(this, body.move(0, -.15, 0));
    }

    private void chooseLanding(ServerLevel level, Vec3 focus) {
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            Vec3 around = focus.add(Math.cos(angle) * 5, 0, Math.sin(angle) * 5);
            BlockPos column = BlockPos.containing(around);
            if (!level.hasChunkAt(column)) continue;
            Vec3 ground = Vec3.atBottomCenterOf(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column));
            if (Math.abs(ground.y - focus.y) > 8 || !canStandAt(level, ground)) continue;
            landingPosition = ground; groundMode = 1; movementTicks = 140;
            return;
        }
    }

    private void resumeFlight() {
        groundAbilityItem = null;
        groundMode = 0; movementTicks = 160 + random.nextInt(161); landingPosition = null;
        flightDestination = position().add(0, 8 + random.nextInt(8), 0);
        flightTicks = 100; flightMode = 2; flightSpeed = .3;
        setOnGround(false); setDeltaMovement(Vec3.ZERO); flightAnimation = null;
        takeoffTicks = RigAnimationSpecs.get(RigAnimationId.HEROBRINE_GOD_INIT).durationTicks();
        RigAnimationController.playHeldPose(this, RigAnimationId.HEROBRINE_GOD_INIT);
    }

    public void reactToAttack() {
        if (!(level() instanceof ServerLevel level) || phase() != 1 || retreatCooldown > 0 || isSustainedCasting()
                || groundMode != 2 && !onGround()) return;
        for (int attempt = 0; attempt < 8; attempt++) {
            Vec3 sky = position().add((random.nextDouble() - .5) * 12, 14 + random.nextInt(9), (random.nextDouble() - .5) * 12);
            if (sky.y + getBbHeight() >= level.getMaxBuildHeight()) continue;
            if (GodAbilities.teleport(level, this, sky)) {
                GodExecution.release(this);
                retreatCooldown = 40; castTicks = 0; groundAttackTicks = 0; resumeFlight();
                break;
            }
        }
    }

    private void performAbility(ServerLevel level, LivingEntity victim, int ability) {
        switch (ability) {
            case 0 -> obsidianCube(level, victim.blockPosition());
            case METEOR_RAIN -> rain(victim.position());
            case 2 -> crucifix(level, victim.blockPosition());
            case 3 -> { /* GodExecution owns the held victim and the tick-26 neck crack. */ }
            case 4 -> {
                placeObsidian(level, victim.blockPosition());
                placeObsidian(level, victim.blockPosition().above());
            }
            case 5 -> GodAbilities.pillars(level, this, victim);
            case 6 -> HerobrineUtil.summonObsidianCross(level, this, victim,
                    HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_BLOCK.get().defaultBlockState());
            case 7, 14 -> { /* The two hand entities own volley/thrust timing. */ }
            case 8 -> GodAbilities.weapons(level, this, victim);
            case BLACK_HOLE -> GodAbilities.blackHole(level, this);
            case 10 -> GodAbilities.clones(level, this, victim);
            case 11 -> GodAbilities.stomp(level, this, victim);
            case 12 -> GodAbilities.spikes(level, this, victim, 1);
            case 13 -> GodAbilities.spikes(level, this, victim, 2);
        }
    }

    private void teleportBehind(ServerLevel level, LivingEntity victim) {
        Vec3 look = victim.getLookAngle().multiply(1,0,1).normalize();
        if (look.lengthSqr() < 0.01) look = new Vec3(0,0,1);
        Vec3 destination = victim.position().subtract(look.scale(2.5));
        AABB box = getBoundingBox().move(destination.subtract(position()));
        if (level.hasChunkAt(BlockPos.containing(destination)) && level.getWorldBorder().isWithinBounds(box)
                && level.noCollision(this, box)) {
            if (GodAbilities.teleport(level, this, destination)) {
                groundMode = canStandAt(level, position()) ? 2 : 0;
                setOnGround(groundMode == 2);
                movementTicks = 160; landingPosition = null; flightDestination = null;
            }
        }
        face(victim);
    }

    public boolean validVictim(LivingEntity entity) {
        return entity.isAlive() && !HerobrineUtil.isHerobrineFaction(entity)
                && (!(entity instanceof Player player) || !player.isCreative() && !player.isSpectator())
                && (entity instanceof Player || entity instanceof AVNpc || ModList.get().isLoaded("smart_npc") && SmartNpc.isSmartNpc(entity));
    }

    private void selectVictim(ServerLevel level) {
        victimId = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(36), this::validVictim).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).map(LivingEntity::getUUID).orElse(null);
    }

    /** Converts a Smart NPC victim of Herobrine's lethal hit into a low clone. */
    public boolean possessNpc(LivingEntity victim) {
        return possessNpc(this, victim);
    }

    public static boolean possessNpc(@Nullable HerobrineEntity owner, LivingEntity victim) {
        if (!(victim.level() instanceof ServerLevel level) || owner != null && (owner.level() != level || !owner.isAlive())
                || !victim.isAlive() || HerobrineUtil.isHerobrineFaction(victim)) return false;
        if (ModList.get().isLoaded("smart_npc") && SmartNpc.isSmartNpc(victim)) {
            Mob clone = level.random.nextBoolean() ? HerobrineVesselsModEntities.LOW_HEROBRINE_CLONE.get().create(level)
                    : HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get().create(level);
            if (clone == null) return false;
            clone.moveTo(victim.getX(), victim.getY(), victim.getZ(), victim.getYRot(), victim.getXRot());
            clone.finalizeSpawn(level, level.getCurrentDifficultyAt(clone.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            for (EquipmentSlot slot : EquipmentSlot.values()) clone.setItemSlot(slot, victim.getItemBySlot(slot).copy());
            HerobrineSmartNpcCompat.copyPlayerNpcIdentity(victim, clone);
            if (owner != null) clone.getPersistentData().putUUID("TrueHerobrineMaster", owner.getUUID());
            if (!level.addFreshEntity(clone)) return false;
            HerobrineTransformation.begin(victim, clone);
            victim.getPersistentData().putBoolean("die_by_possess", true);
            victim.discard();
            return true;
        }
        return false;
    }

    private void rain(Vec3 target) {
        meteorTarget = target;
        meteorsRemaining = 36;
    }

    private void tickMeteorRain(ServerLevel level) {
        if (meteorsRemaining <= 0 || meteorTarget == null || eventAge % 4 != 0) return;
        for (int i = 0; i < 2 && meteorsRemaining > 0 && sustainedEffects.size() < 12; i++) {
            Vec3 aim = meteorTarget.add((random.nextDouble() - 0.5) * 12, 0.5, (random.nextDouble() - 0.5) * 12);
            Vec3 from = aim.add((random.nextDouble() - 0.5) * 32,
                    40 + random.nextDouble() * 24, (random.nextDouble() - 0.5) * 32);
            from = new Vec3(from.x, Math.min(level.getMaxBuildHeight() - 2, from.y), from.z);
            if (!level.hasChunkAt(BlockPos.containing(from)) || !level.getWorldBorder().isWithinBounds(BlockPos.containing(from))) { meteorsRemaining--; continue; }
            HerobrineMeteoriteEntity meteor = HerobrineVesselsModEntities.HEROBRINE_METEORITE.get().create(level);
            if (meteor == null) break;
            meteor.moveTo(from.x, from.y, from.z, 0, 0);
            meteor.setPosToAim(aim);
            meteor.getPersistentData().putUUID(GodAbilities.METEOR_OWNER, getUUID());
            meteor.finalizeSpawn(level, level.getCurrentDifficultyAt(meteor.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            if (level.addFreshEntity(meteor)) trackCastEffect(meteor, 100);
            meteorsRemaining--;
        }
    }

    private void crucifix(ServerLevel level, BlockPos feet) {
        for (int y=0;y<=4;y++) placeObsidian(level, feet.above(y));
        for (int x=-2;x<=2;x++) placeObsidian(level, feet.offset(x,3,0));
    }

    private void obsidianCube(ServerLevel level, BlockPos feet) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = 0; y < 3; y++)
            placeObsidian(level, feet.offset(x, y, z));
    }

    private void placeObsidianLayer(ServerLevel level, BlockPos center) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++)
            placeObsidian(level, center.offset(x, 0, z));
    }

    private void cage(ServerLevel level, BlockPos feet) {
        for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) for(int y=0;y<=4;y++)
            if (Math.abs(x)==2 || Math.abs(z)==2 || y==4) placeObsidian(level, feet.offset(x,y,z));
    }

    private void placeObsidian(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos) || level.isOutsideBuildHeight(pos)) return;
        // Placement and ownership only. The existing block owns all damage and expiry behavior.
        HerobrineUtil.placeIfReplaceable(level, pos, HerobrineVesselsModBlocks.OBSIDIAN_BLOCK.get().defaultBlockState(), this);
    }

    public void beginWithdrawal() {
        beginWithdrawal(false);
    }

    private void beginWithdrawal(boolean withObsidian) {
        if (!(level() instanceof ServerLevel level) || phase()>=2 || !initialized) return;
        if (realmBoss) return;
        MobSpeech.stop(this);
        if (arrivalTimerBound) WorldEventQueue.get(level).cancel(level, getUUID());
        if (!withObsidian) RealmProgression.recallFollowers(this);
        GodExecution.release(this);
        groundAbilityItem = null;
        entityData.set(PHASE, 2);
        setInvisible(false);
        eventBar.removeAllPlayers();
        endSustainedCast();
        GodAbilities.dismiss(level, this);
        super.setHealth(getMaxHealth());
        deathTime = 0;
        departureTicks=0;
        obsidianDeparture = withObsidian;
        setDeltaMovement(Vec3.ZERO);
        if (withObsidian) {
            // /stop_arrive can expire while the entrance is still buried, or immediately after a plunge.
            if (level.getBlockCollisions(this, getBoundingBox()).iterator().hasNext()) {
                int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, getBlockX(), getBlockZ());
                if (getY() < surface) teleportTo(getX(), surface, getZ());
            }
            noPhysics = true;
            RigAnimationController.play(this, RigAnimationId.HEROBRINE_GOD_SWING_HANDS);
            GodAbilities.handObsidian(level, this, null, 2, 53);
            RealmCinematicShots.departure(this);
            return;
        }
        RigAnimationController.play(this, RigAnimationId.POINT_LEFT_HAND_MIDDLE);
        cage(level, blockPosition().below());
        // Close the floor as well: the airborne shell must cover him from below.
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) placeObsidian(level, blockPosition().offset(x,-1,z));
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (realmBoss && level() instanceof ServerLevel level) {
            if (!acceptsFightDamage(source)) return false;
            if (!Float.isFinite(amount) || amount <= 0) return false;
            float available = getHealth() - RealmProgression.get(level.getServer()).healthFloor(this);
            if (available <= 0) return false;
            GodExecution.release(this);
            return super.hurt(source, Math.min(amount, available));
        }
        if (amount > 0 && source.getEntity() != this && source.getEntity() != null) {
            if (source.getEntity() instanceof ServerPlayer && level() instanceof ServerLevel level && phase() >= 0 && phase() < 2) {
                CommonUtil.damageBlocked(source, this, level);
            }
            reactToAttack();
        }
        return false;
    }
    private static boolean isEnchantedArrow(DamageSource source) {
        return source.getDirectEntity() instanceof EnchantedArrowEntity;
    }
    private boolean acceptsFightDamage(DamageSource source) {
        if (isEnchantedArrow(source)) return true;
        return !RealmProgression.inRealm(this) && source.getDirectEntity() instanceof LivingEntity
                && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO));
    }

    @Override public boolean isInvulnerableTo(DamageSource source) {
        return !realmBoss || !acceptsFightDamage(source) || super.isInvulnerableTo(source);
    }
    @Override public void knockback(double strength, double x, double z) {}
    @Override protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
        // The scripted cape reward is emitted after dissolution.
    }
    @Override public void die(DamageSource source) {
        if (realmBoss) {
            if (dead) return;
            super.die(source);
            if (!dead) return;
            endSustainedCast();
            GodExecution.release(this);
            eventBar.removeAllPlayers();
            if (level() instanceof ServerLevel level) {
                GodAbilities.dismiss(level, this);
                level.playSound(null, blockPosition(), SoundEvents.ENDER_DRAGON_DEATH, SoundSource.HOSTILE, 2, .8F);
                entityData.set(DISSOLVE, Math.max(1, dissolutionTicks()));
                startVictory(level);
            }
        } else beginWithdrawal();
    }
    private void startVictory(ServerLevel level) {
        if (victoryTriggered) return;
        victoryTriggered = true;
        RealmProgression.get(level.getServer()).onGodDefeated(this);
        RealmCinematicShots.death(this, Math.max(1, DEATH_SCENE_TICKS - dissolutionTicks()));
    }
    @Override protected void tickDeath() {
        if (!isRealmBoss()) { super.tickDeath(); return; }
        deathTime = Math.min(DEATH_DURATION, deathTime + 1);
        setDeltaMovement(Vec3.ZERO); setNoGravity(true);
        if (!(level() instanceof ServerLevel level)) return;
        if (!dead && dissolutionTicks() == 0) return;
        startVictory(level);
        int age = Math.min(DEATH_SCENE_TICKS, dissolutionTicks() + 1);
        entityData.set(DISSOLVE, age);
        if (age < DEATH_DURATION) {
            setPos(getX(), getY() + .008, getZ());
            if (age % 40 == 0) level.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 1, 1.5F);
            return;
        }
        if (!capeDropped) {
            capeDropped = true;
            var reward = spawnAtLocation(HerobrineVesselsModItems.HEROBRINE_CAPE.get().getDefaultInstance(), 1.15F);
            if (reward != null) {
                HerobrineCapeItem.beginReveal(reward);
                rewardUuid = reward.getUUID();
                entityData.set(REWARD_ENTITY, reward.getId());
            }
        } else if (rewardUuid != null && rewardEntityId() < 0 && level.getEntity(rewardUuid) instanceof ItemEntity reward) {
            entityData.set(REWARD_ENTITY, reward.getId());
        }
        if (age >= DEATH_SCENE_TICKS) discardEvent();
    }
    @Override public void kill() { if (realmBoss) hurt(damageSources().genericKill(), getMaxHealth()); else beginWithdrawal(); }
    @Override public void setHealth(float health) {
        if (realmBoss && initialized && !Float.isFinite(health)) return;
        if (realmBoss && initialized && level() instanceof ServerLevel level && Float.isFinite(health)) health = Math.max(RealmProgression.get(level.getServer()).healthFloor(this), health);
        if (!realmBoss && initialized && (!Float.isFinite(health) || health<=0)) { beginWithdrawal(); return; }
        super.setHealth(health);
    }
    @Override public void remove(RemovalReason reason) {
        if (!realmBoss && initialized && !finalRemoval && !level().isClientSide && (reason==RemovalReason.KILLED || reason==RemovalReason.DISCARDED)) { beginWithdrawal(); return; }
        if (arrivalTimerBound && reason.shouldDestroy() && level() instanceof ServerLevel level)
            WorldEventQueue.get(level).cancel(level, getUUID());
        if (!level().isClientSide && isSustainedCasting()) {
            if (reason.shouldDestroy()) endSustainedCast();
            else RigAnimationController.endChoreographyPose(this);
        }
        GodExecution.release(this);
        eventBar.removeAllPlayers();
        super.remove(reason);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GodDissolve", dissolutionTicks()); tag.putBoolean("GodCapeDropped", capeDropped);
        tag.putBoolean("GodVictoryTriggered", victoryTriggered);
        if (rewardUuid != null) tag.putUUID("GodCapeReward", rewardUuid);
        if (fightModeRequested) tag.putBoolean("FightMode", true);
        tag.putBoolean("RealmBoss", realmBoss); tag.putInt("EliteSummonTicks", eliteSummonTicks);
        tag.putBoolean("GodQuietArrival", quietArrival);
        tag.putBoolean("GodPortalDeparture", obsidianDeparture);
        tag.putInt("GodEventAge",eventAge); tag.putInt("GodPhase",phase()); tag.putInt("GodDeparture",departureTicks); tag.putInt("GodAbility",abilityIndex);
        tag.putLong("GodDeadline", eventDeadline); tag.putInt("GodDuration", eventDuration);
        tag.putInt("GodPreludeDuration", legacyWarningTicks);
        if(anchor!=null) {tag.putDouble("GodAnchorX",anchor.x);tag.putDouble("GodAnchorY",anchor.y);tag.putDouble("GodAnchorZ",anchor.z);}
        if (isSustainedCasting()) {
            var cast = new CompoundTag();
            cast.putInt("Ability", entityData.get(SUSTAINED_ABILITY));
            cast.putLong("Start", entityData.get(SUSTAINED_CAST_START));
            cast.putBoolean("Released", sustainedCastReleased);
            if (victimId != null) cast.putUUID("Victim", victimId);
            if (meteorTarget != null) {
                cast.putDouble("MeteorX", meteorTarget.x);
                cast.putDouble("MeteorY", meteorTarget.y);
                cast.putDouble("MeteorZ", meteorTarget.z);
                cast.putInt("Remaining", meteorsRemaining);
            }
            ListTag effects = new ListTag();
            sustainedEffects.forEach((id, expiry) -> {
                var effect = new CompoundTag();
                effect.putUUID("Id", id);
                effect.putLong("Expiry", expiry);
                effects.add(effect);
            });
            cast.put("Effects", effects);
            tag.put("GodSustainedCast", cast);
        }
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        fightModeRequested = tag.getBoolean("FightMode");
        realmBoss = tag.getBoolean("RealmBoss"); entityData.set(REALM_BOSS, realmBoss); eliteSummonTicks = tag.getInt("EliteSummonTicks");
        entityData.set(DISSOLVE, tag.getInt("GodDissolve")); capeDropped = tag.getBoolean("GodCapeDropped");
        victoryTriggered = tag.getBoolean("GodVictoryTriggered");
        rewardUuid = tag.hasUUID("GodCapeReward") ? tag.getUUID("GodCapeReward") : null;
        quietArrival = tag.getBoolean("GodQuietArrival");
        obsidianDeparture = tag.getBoolean("GodPortalDeparture");
        super.readAdditionalSaveData(tag);
        if (realmBoss) setInvulnerable(false);
        eventAge=tag.getInt("GodEventAge");entityData.set(PHASE,tag.contains("GodPhase") ? tag.getInt("GodPhase") : -1);departureTicks=tag.getInt("GodDeparture");abilityIndex=tag.getInt("GodAbility");
        eventDuration=tag.contains("GodDuration") ? tag.getInt("GodDuration") : 1800;
        eventDeadline=tag.contains("GodDeadline") ? tag.getLong("GodDeadline") : level().getGameTime()+Math.max(1,1800-eventAge);
        legacyWarningTicks=tag.getInt("GodPreludeDuration")==100 ? 100 : 600;
        if (phase() == 2 && obsidianDeparture && departureTicks >= DEPARTURE_HIDE_TICK) entityData.set(PHASE, 3);
        setInvisible(phase() < 0 || phase() == 3);
        if(tag.contains("GodAnchorX")) anchor=new Vec3(tag.getDouble("GodAnchorX"),tag.getDouble("GodAnchorY"),tag.getDouble("GodAnchorZ"));
        var cast = tag.getCompound("GodSustainedCast");
        int ability = cast.getInt("Ability");
        if (phase() == 1 && (ability == METEOR_RAIN || ability == BLACK_HOLE)) {
            entityData.set(SUSTAINED_ABILITY, ability);
            entityData.set(SUSTAINED_CAST_START, cast.getLong("Start"));
            sustainedCastReleased = cast.getBoolean("Released");
            if (cast.hasUUID("Victim")) victimId = cast.getUUID("Victim");
            if (cast.contains("MeteorX")) {
                meteorTarget = new Vec3(cast.getDouble("MeteorX"), cast.getDouble("MeteorY"), cast.getDouble("MeteorZ"));
                meteorsRemaining = Math.max(0, cast.getInt("Remaining"));
            }
            for (Tag entry : cast.getList("Effects", Tag.TAG_COMPOUND)) {
                CompoundTag effect = (CompoundTag)entry;
                if (effect.hasUUID("Id")) sustainedEffects.put(effect.getUUID("Id"), effect.getLong("Expiry"));
            }
        }
    }
}
