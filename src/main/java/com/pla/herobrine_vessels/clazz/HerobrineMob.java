package com.pla.herobrine_vessels.clazz;

import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import net.neoforged.neoforge.common.damagesource.DamageContainer;

import net.neoforged.neoforge.common.NeoForge;

import com.pla.annoyinglib.util.EnchantmentUtil;

import com.pla.annoyinglib.util.ItemStackData;
import com.pla.herobrine_vessels.world.RealmProgression;
import com.pla.herobrine_vessels.world.ElitePhaseTransition;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.annoyinglib.speech.MobSpeech;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.herobrine_vessels.entity.goal.FollowInvasionLeaderGoal;

import com.pla.annoyinglib.config.AnnoyingLibConfig;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.annoyinglib.clazz.BurstProtectEntity;
import com.pla.annoyinglib.clazz.CombatVoiceLineEntity;
import com.pla.annoyinglib.clazz.DangerousReaction;
import com.pla.annoyinglib.clazz.ForceTickEntity;
import com.pla.annoyinglib.clazz.RollItemUser;
import com.pla.annoyinglib.util.CommonGoals;
import com.pla.annoyinglib.util.CommonUtil;
import com.pla.herobrine_vessels.entity.AegisHerobrineEntity;
import com.pla.herobrine_vessels.entity.ArmoredHerobrineEntity;
import com.pla.herobrine_vessels.entity.EliteHerobrineKnockedEntity;
import com.pla.herobrine_vessels.entity.GlaiveHerobrineEntity;
import com.pla.herobrine_vessels.entity.Herobrine7Entity;
import com.pla.herobrine_vessels.entity.HerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.LowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.LowShadowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.NullEntity;
import com.pla.herobrine_vessels.entity.ReaperHerobrineEntity;
import com.pla.herobrine_vessels.entity.ShadowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.ShadowHerobrineEntity;
import com.pla.herobrine_vessels.entity.SledgehammerHerobrineEntity;
import com.pla.herobrine_vessels.entity.SwordsmanHerobrineEntity;
import com.pla.herobrine_vessels.entity.TransporterHerobrineCloneEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.init.HerobrineVesselsModParticleTypes;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;
import com.pla.herobrine_vessels.util.HerobrinePortalUtil;
import com.pla.herobrine_vessels.util.HerobrineUtil;
import com.pla.herobrine_vessels.util.ShrineIntro;
import javax.annotation.Nullable;
import com.pla.herobrine_vessels.blockentity.CryingObsidianBlockEntity;
import com.pla.herobrine_vessels.blockentity.ObsidianBlockEntity;
import com.pla.herobrine_vessels.blockentity.ShadowObsidianBlockEntity;
import com.pla.annoyinglib.entity.*;
import com.pla.herobrine_vessels.entity.goal.HerobrineHealingGoal;
import com.pla.herobrine_vessels.entity.goal.HerobrineDodgeGoal;
import com.pla.herobrine_vessels.entity.goal.HerobrineEscapeHoleGoal;
import com.pla.annoyinglib.entity.goal.RetargetCloserThreatGoal;
import com.pla.annoyinglib.entity.goal.RollItemGoal;
import com.pla.annoyinglib.init.*;
import com.pla.annoyinglib.rig.LockableRigAttackAnimation;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigStunEscapeEntity;
import com.pla.annoyinglib.rig.RigStunController;
import com.pla.herobrine_vessels.network.ClientboundHerobrinePortalFx;
import com.pla.herobrine_vessels.spawnhandler.HerobrineMobData;
import com.pla.annoyinglib.task.DelayedTask;
import com.pla.annoyinglib.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import com.pla.herobrine_vessels.util.HerobrineSpeech;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.NotNull;
import java.util.*;
import static com.pla.herobrine_vessels.util.HerobrinePortalUtil.*;

public class HerobrineMob extends Monster implements ForceTickEntity, BurstProtectEntity, CombatVoiceLineEntity, LockableRigAttackAnimation, RigStunEscapeEntity, DangerousReaction {
    @Override public void playCombatVoice(Mob self, SoundEvent sound) {
        if (isRealmActivation()) return;
        if (!HerobrineSpeech.vesselVoice(this, sound, .5F, 1)) {
            CombatVoiceLineEntity.super.playCombatVoice(self, sound);
        }
    }

    @Override public void playSound(SoundEvent sound, float volume, float pitch) {
        if (isRealmActivation()) return;
        if (!HerobrineSpeech.vesselVoice(this, sound, volume, pitch)) super.playSound(sound, volume, pitch);
    }

    private static final EntityDataAccessor<Long> ELITE_PHASE_START = SynchedEntityData.defineId(HerobrineMob.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> COMBAT_FORM = SynchedEntityData.defineId(HerobrineMob.class, EntityDataSerializers.INT);
    public static final int REALM_ACTIVATION_TICKS = 60;
    private static final EntityDataAccessor<Long> REALM_ACTIVATION_START = SynchedEntityData.defineId(HerobrineMob.class, EntityDataSerializers.LONG);
    private boolean realmActivationPriorNoAi, realmActivationPriorNoGravity, realmActivationPriorSilent;
    public static final int ELITE_PHASE_RETRACT_TICKS = 40;
    public static final int ELITE_PHASE_TOTAL_TICKS = RigAnimationSpecs.ELITE_PHASE_SCENE_TICKS + ELITE_PHASE_RETRACT_TICKS;
    private boolean elitePhaseUsed, elitePhaseHealed;
    private boolean elitePhasePriorNoAi, elitePhasePriorNoGravity, elitePhaseVoiceStarted;
    private double elitePhaseBaseY;
    private int elitePhaseLandingTicks;
    private double elitePhaseLandingSpeed;

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ELITE_PHASE_START, -1L);
        builder.define(COMBAT_FORM, 0);
        builder.define(REALM_ACTIVATION_START, -1L);
    }

    public boolean isRealmActivation() { return entityData.get(REALM_ACTIVATION_START) >= 0; }
    public int realmActivationElapsed() {
        return isRealmActivation() ? (int)Math.max(0, level().getGameTime() - entityData.get(REALM_ACTIVATION_START)) : 0;
    }
    /** Only RealmProgression's prepared second-form guardians call this; it is not a cinematic. */
    public void beginRealmActivation() {
        if (!(level() instanceof ServerLevel server) || !isAlive() || isRealmActivation()
                || !getPersistentData().getBoolean("RealmSecondFormEquipped")
                || getPersistentData().getBoolean("RealmActivationUsed")) return;
        RigStunController.clear(this);
        realmActivationPriorNoAi = isNoAi(); realmActivationPriorNoGravity = isNoGravity();
        realmActivationPriorSilent = isSilent();
        getPersistentData().putBoolean("RealmActivationUsed", true);
        elitePhaseUsed = true;
        entityData.set(REALM_ACTIVATION_START, server.getGameTime());
        getNavigation().stop(); setDeltaMovement(Vec3.ZERO);
        setNoAi(true); setNoGravity(true); setSilent(true);
        RigAnimationController.beginChoreographyPose(this, RigAnimationId.ELITE_PHASE_WORLD, REALM_ACTIVATION_TICKS);
    }
    private void tickRealmActivation() {
        if (!isAlive() || realmActivationElapsed() >= REALM_ACTIVATION_TICKS) {
            RigAnimationController.endChoreographyPose(this);
            RigAnimationController.stop(this, RigAnimationId.ELITE_PHASE_WORLD);
            entityData.set(REALM_ACTIVATION_START, -1L);
            setNoAi(realmActivationPriorNoAi); setNoGravity(realmActivationPriorNoGravity);
            setSilent(realmActivationPriorSilent);
            return;
        }
        if (!RigAnimationController.hasChoreographyPose(this))
            RigAnimationController.beginChoreographyPose(this, RigAnimationId.ELITE_PHASE_WORLD,
                    REALM_ACTIVATION_TICKS - realmActivationElapsed());
        getNavigation().stop(); setDeltaMovement(Vec3.ZERO); fallDistance = 0;
        setNoAi(true); setNoGravity(true); setSilent(true);
    }

    public boolean isElitePhaseTransition() { return entityData.get(ELITE_PHASE_START) >= 0; }
    public int elitePhaseElapsed() {
        return isElitePhaseTransition() ? (int)Math.max(0, level().getGameTime() - entityData.get(ELITE_PHASE_START)) : 0;
    }
    public boolean hasUsedElitePhase() { return elitePhaseUsed; }
    private boolean canBeginElitePhase() {
        return !elitePhaseUsed && !sacrificing && !hasSpawnProtection() && getState() == 0 && isAlive()
                && (this instanceof AegisHerobrineEntity || this instanceof SledgehammerHerobrineEntity
                || this instanceof SwordsmanHerobrineEntity || this instanceof ReaperHerobrineEntity
                || this instanceof GlaiveHerobrineEntity || this instanceof NullEntity || this instanceof ShadowHerobrineEntity);
    }

    private void beginElitePhase(ServerLevel server) {
        if (!canBeginElitePhase()) return;
        elitePhaseUsed = true;
        // Capture the mob's real AI policy, not a temporary NoAI lock from the triggering hit's stun.
        RigStunController.clear(this);
        cleanupEliteHelpers(server);
        if (this instanceof ShadowHerobrineEntity shadow) shadow.clearDarkOb();
        if (this instanceof NullEntity nullActor) nullActor.setSpinningToAllWeaponsAvailableFor5seconds();
        elitePhasePriorNoAi = isNoAi(); elitePhasePriorNoGravity = isNoGravity();
        elitePhaseVoiceStarted = false; elitePhaseHealed = false; elitePhaseBaseY = getY();
        entityData.set(ELITE_PHASE_START, server.getGameTime());
        sacrificing = true; healing = false;
        sacrificingAnimationCooldown = ELITE_PHASE_TOTAL_TICKS;
        getNavigation().stop(); setDeltaMovement(Vec3.ZERO); setNoAi(true); setNoGravity(true);
        if (!(this instanceof NullEntity)) {
            setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
        RigAnimationController.beginChoreographyPose(this, RigAnimationId.ELITE_PHASE_WORLD, ELITE_PHASE_TOTAL_TICKS);
        ElitePhaseTransition.start(this);
    }

    private void cleanupEliteHelpers(ServerLevel server) {
        for (int i = 0; i < boundCloneIds.length; i++) {
            Entity helper = boundCloneIds[i] == null ? null : server.getEntity(boundCloneIds[i]);
            if (helper instanceof LowShadowHerobrineCloneEntity low) {
                low.setSacrificing(false); low.setHealing(false); low.setAutoKill(true); low.discard();
            }
            boundClones[i] = null;
            boundCloneIds[i] = null;
        }
    }

    private void tickElitePhase(ServerLevel server) {
        if (!isAlive()) { RigAnimationController.endChoreographyPose(this); cleanupEliteHelpers(server); return; }
        int elapsed = elitePhaseElapsed();
        sacrificingAnimationCooldown = Math.max(1, ELITE_PHASE_TOTAL_TICKS - elapsed);
        if (elapsed < ELITE_PHASE_TOTAL_TICKS && !RigAnimationController.hasChoreographyPose(this))
            RigAnimationController.beginChoreographyPose(this, RigAnimationId.ELITE_PHASE_WORLD, sacrificingAnimationCooldown);
        getNavigation().stop(); setDeltaMovement(Vec3.ZERO); setNoAi(true); setNoGravity(true);
        // Helpers exist only in the viewer's spirit realm. Clean legacy active-save helpers once.
        if (Arrays.stream(boundCloneIds).anyMatch(Objects::nonNull)) cleanupEliteHelpers(server);
        double rise = Math.min(1, elapsed / 45.0);
        rise = rise * rise * (3 - 2 * rise);
        double dy = elitePhaseBaseY + rise - getY();
        if (dy > 0) move(net.minecraft.world.entity.MoverType.SELF, new Vec3(0, Math.min(.08, dy), 0));
        fallDistance = 0;
        if (!elitePhaseVoiceStarted && elapsed >= RigAnimationSpecs.ELITE_PHASE_APPROACH_TICKS) {
            elitePhaseVoiceStarted = true;
        MobSpeech.play(this, ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "elite_phase/caster"),
                HerobrineVesselsModSounds.ELITE_FORM_TRANSFORM.getId(), RigAnimationSpecs.ELITE_PHASE_SPEECH_TICKS,
                AnnoyingLibConfig.TURN_ON_NPC_VOICE.get() ? 1F : 0F, 1F);
        }
        if (elapsed >= RigAnimationSpecs.ELITE_PHASE_SCENE_TICKS && !elitePhaseHealed) {
            setHealth(getMaxHealth()); elitePhaseHealed = true;
        }
        if (elapsed >= ELITE_PHASE_TOTAL_TICKS) {
            // Equipment/state release is independent of helper survival or any viewer's camera.
            RigAnimationController.endChoreographyPose(this);
            recoverAfterSacrificing();
            RigAnimationController.stop(this, RigAnimationId.ELITE_PHASE_WORLD);
            entityData.set(ELITE_PHASE_START, -1L);
            setNoGravity(elitePhasePriorNoGravity);
            cleanupEliteHelpers(server);
            elitePhaseLandingTicks = RigAnimationSpecs.get(RigAnimationId.LANDING).durationTicks();
            elitePhaseLandingSpeed = 0;
        }
    }

    private void tickElitePhaseLanding() {
        if (elitePhaseLandingTicks <= 0) return;
        if (!isAlive() || isPassenger() || RigStunController.currentAnimation(this) != RigAnimationId.LANDING) {
            elitePhaseLandingTicks = 0;
            return;
        }
        elitePhaseLandingTicks--;
        double remaining = getY() - elitePhaseBaseY;
        if (remaining <= 0) { elitePhaseLandingTicks = 0; return; }
        // LANDING locks AI, which also stops normal mob travel. Move the raised body down
        // during that pose, with collision, without releasing combat AI or changing gravity policy.
        elitePhaseLandingSpeed = (elitePhaseLandingSpeed + .08) * .98;
        move(net.minecraft.world.entity.MoverType.SELF,
                new Vec3(0, -Math.min(remaining, elitePhaseLandingSpeed), 0));
        setDeltaMovement(Vec3.ZERO);
        fallDistance = 0;
        if (verticalCollisionBelow) elitePhaseLandingTicks = 0;
    }

    private boolean renderPortal = false;
    private int recallTicks = 0;
    private String chatName;
    private boolean neverRecall = false;
    private UUID gregUUID = null;
    private boolean initialSpawn = true;
    private long spawnAnimationEndTick = -1L;
    private boolean spawnAnimationPriorNoAi;
    private BlockPos lastFeetPos = null;
    private EliteHerobrineKnockedEntity protectEntity;
    private UUID protectUUID;
    private int sacrificingAnimationCooldown = 0;
    private boolean sacrificing = false;
    private boolean healing = false;
    private int healingCooldown;
    private int stunEscapeCooldown = 0;
    private Entity blockDamage = null;
    private int swapWeaponCooldown;
    private int voiceCooldown = 0;
    private int rigAttackAnimationLockCount;
    private boolean spinningWeaponInitActive;
    private HerobrineEscapeHoleGoal escapeHoleGoal;

    @Override
    public void lock() {
        this.rigAttackAnimationLockCount++;
    }

    @Override
    public void unlock() {
        if (this.rigAttackAnimationLockCount > 0) this.rigAttackAnimationLockCount--;
    }

    @Override
    public boolean isLocked() {
        return this.rigAttackAnimationLockCount > 0;
    }

    public boolean isHoleEscapeActive() {
        return this.escapeHoleGoal != null && this.escapeHoleGoal.ownsEscape();
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity current = this.getTarget();
        if (target == null && this.isHoleEscapeActive() && !this.isNoAi() && !this.isHealing() && !this.isSacrificing()
                && current != null && current.isAlive()
                && !current.isRemoved() && !this.isAlliedTo(current) && current.level() == this.level()
                && this.distanceToSqr(current) <= 28.0D * 28.0D
                && !(current instanceof net.minecraft.world.entity.player.Player player
                && (player.isCreative() || player.isSpectator()))) return;
        super.setTarget(target);
    }

    @Override
    public int getVoiceCooldown() {
        return voiceCooldown;
    }

    @Override
    public void setVoiceCooldown(int cooldown) {
        this.voiceCooldown = cooldown;
    }

    public int getStunEscapeCooldown() {
        return stunEscapeCooldown;
    }

    public void setStunEscapeCooldown(int stunEscapeCooldown) {
        this.stunEscapeCooldown = stunEscapeCooldown;
    }

    public void setBlockDamage(Entity blockDamage) {
        this.blockDamage = blockDamage;
    }

    public Entity getBlockDamage() {
        return blockDamage;
    }

    public int getSwapWeaponCooldown() {
        return swapWeaponCooldown;
    }

    private static final String[] BOUND_CLONE_KEYS = {
            "FirstPossessedHerobrineUuid", "SecondPossessedHerobrineUuid",
            "ThirdPossessedHerobrineUuid", "FourthPossessedHerobrineUuid"
    };
    private final Entity[] boundClones = new Entity[BOUND_CLONE_KEYS.length];
    private final UUID[] boundCloneIds = new UUID[BOUND_CLONE_KEYS.length];

    private HerobrineDodgeGoal reactiveDodge;
    private int dodgeCooldown;

    /** Body navigation only; weapon orbit and targeting remain independent. */
    public boolean canKeepCombatPosition() {
        return getState() == 0 && isAlive() && !isNoAi() && !isPassenger()
                && !isElitePhaseTransition() && !isRealmActivation()
                && !RigStunController.isStunned(this) && !RigAnimationController.hasActiveAnimation(this);
    }

    public int getDodgeCooldown() { return dodgeCooldown; }
    public void setDodgeCooldown(int ticks) { dodgeCooldown = Math.max(0, ticks); }
    public boolean canReactiveDodge() {
        if (this instanceof NullEntity) return getState() == 0;
        if (this instanceof ReaperHerobrineEntity) return true;
        return getState() == 1 && (this instanceof AegisHerobrineEntity
                || this instanceof SledgehammerHerobrineEntity || this instanceof SwordsmanHerobrineEntity
                || this instanceof GlaiveHerobrineEntity || this instanceof ShadowHerobrineEntity);
    }

    public int getState() {
        return entityData.get(COMBAT_FORM);
    }

    @Override public boolean shouldIgnoreBurstProtection(LivingEntity self, DamageSource source) {
        return RealmProgression.inRealm(this) || getPersistentData().hasUUID(RealmProgression.ENCOUNTER)
                || BurstProtectEntity.super.shouldIgnoreBurstProtection(self, source);
    }

    public void setState(int state) {
        entityData.set(COMBAT_FORM, state > 0 ? 1 : 0);
    }

    public void setHealingCooldown() {
        this.healingCooldown = random.nextInt(300, 600);
    }

    public int getHealingCooldown() {
        return healingCooldown;
    }

    public Entity getFirstPossessedHerobrine() {
        return boundClones[0];
    }

    public Entity getSecondPossessedHerobrine() {
        return boundClones[1];
    }

    public Entity getThirdPossessedHerobrine() {
        return boundClones[2];
    }

    public Entity getFourthPossessedHerobrine() {
        return boundClones[3];
    }

    public List<Entity> getAliveBoundPossessedHerobrines() {
        List<Entity> bound = new ArrayList<>(boundClones.length);
        for (Entity clone : boundClones) if (clone != null && clone.isAlive()) bound.add(clone);
        return bound;
    }

    public int getSacrificingAnimationCooldown() {
        return sacrificingAnimationCooldown;
    }

    public void rollItem() {
        this.swapWeaponCooldown = new Random().nextInt(100, 200);
    }

    public boolean isAvailableSlot() {
        for (UUID id : boundCloneIds) if (id == null) return true;
        return false;
    }

    public boolean boundPossessed(Entity entity) {
        for (int i = 0; i < boundCloneIds.length; i++) {
            if (boundCloneIds[i] == null) {
                boundCloneIds[i] = entity.getUUID();
                boundClones[i] = entity;
                return true;
            }
        }
        return false;
    }

    private void tickBoundClones(ServerLevel server) {
        boolean removed = false;
        for (int i = 0; i < boundCloneIds.length; i++) {
            if (boundClones[i] == null && boundCloneIds[i] != null)
                boundClones[i] = server.getEntity(boundCloneIds[i]);
            if (boundClones[i] != null && !boundClones[i].isAlive()) {
                boundClones[i] = null;
                boundCloneIds[i] = null;
                removed = true;
            }
        }
        if (removed && healing && getHealingHerobrine() == null) recoverAfterHealing();
    }

    public void setProtectUUID(UUID protectUUID) {
        this.protectUUID = protectUUID;
    }

    public void setProtectEntity(EliteHerobrineKnockedEntity protectEntity) {
        this.protectEntity = protectEntity;
        HerobrineInvasion.inherit(protectEntity, this);
    }

    public void setGregUUID(UUID gregUUID) {
        this.gregUUID = gregUUID;
    }

    public UUID getGregUUID() {
        return gregUUID;
    }

    public void setRecallTicks(int recallTicks) {
        this.recallTicks = recallTicks;
    }

    public int getRecallTicks() {
        return recallTicks;
    }

    public void setRenderPortal(boolean renderPortal) {
        this.renderPortal = renderPortal;
    }

    public String getChatName() {
        return chatName;
    }

    public void setChatName(String chatName) {
        this.chatName = chatName;
    }

    public void setNeverRecall(boolean neverRecall) {
        this.neverRecall = neverRecall;
    }

    public void setInitialSpawn(boolean initialSpawn) {
        this.initialSpawn = initialSpawn;
    }

    public boolean isSacrificing() {
        return sacrificing;
    }

    public boolean isHealing() {
        return healing;
    }

    public void setHealing(boolean healing) {
        this.healing = healing;
    }

    protected HerobrineMob(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
        this.setPathfindingMalus(PathType.LAVA, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
    }

    public static class AnyFluidPathNavigation extends GroundPathNavigation {
        public AnyFluidPathNavigation(Mob mob, Level level) {
            super(mob, level);
        }

        @Override
        protected @NotNull PathFinder createPathFinder(int maxVisitedNodes) {
            this.nodeEvaluator = new WalkNodeEvaluator();
            this.nodeEvaluator.setCanPassDoors(true);
            return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
        }

        @Override
        protected boolean hasValidPathType(@NotNull PathType type) {
            if (type == PathType.WATER
                    || type == PathType.WATER_BORDER
                    || type == PathType.LAVA
                    || type == PathType.DANGER_FIRE
                    || type == PathType.DAMAGE_FIRE) {
                return true;
            }
            return super.hasValidPathType(type);
        }

        @Override
        public boolean isStableDestination(@NotNull BlockPos blockPos) {
            return this.level.getFluidState(blockPos).getType() != Fluids.EMPTY || super.isStableDestination(blockPos);
        }
    }


    private Entity getHealingHerobrine() {
        if (!isHealing()) return null;
        for (Entity clone : boundClones) {
            if (clone instanceof LowShadowHerobrineCloneEntity low && low.isHealing()) return low;
            if (clone instanceof LowHerobrineCloneEntity low && low.isHealing()) return low;
        }
        return null;
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(4, new FollowInvasionLeaderGoal(this));
        reactiveDodge = new HerobrineDodgeGoal(this);
        this.goalSelector.addGoal(-3, reactiveDodge);
        this.targetSelector.addGoal(0, new RetargetCloserThreatGoal(this));
        CommonGoals.registerDangerousReactionGoals(this);
        if (!(this instanceof NullEntity)) {
            this.escapeHoleGoal = new HerobrineEscapeHoleGoal(this);
            this.goalSelector.addGoal(-4, this.escapeHoleGoal);
        }
        this.goalSelector.addGoal(1, new HerobrineHealingGoal(this));
        if (this instanceof RollItemUser) {
            this.goalSelector.addGoal(1, new RollItemGoal(this));
        }
        this.goalSelector.addGoal(1, new Goal() {
            @Override
            public boolean canUse() {
                return protectEntity != null && protectEntity.isAlive() && distanceTo(protectEntity) > (float)10.0D * 0.9F;
            }

            @Override
            public void tick() {
                if (protectEntity != null && protectEntity.isAlive()) {
                    getNavigation().moveTo(protectEntity, 2.0D);
                    getLookControl().setLookAt(protectEntity, 30.0F, 30.0F);
                    if (distanceToSqr(protectEntity) > 10.0D) {
                        if (getNavigation().isDone()) {
                            getNavigation().moveTo(protectEntity, 2.0D);
                        }
                    } else {
                        getNavigation().stop();
                    }
                }
            }

            @Override
            public boolean canContinueToUse() {
                return protectEntity != null && protectEntity.isAlive() && distanceTo(protectEntity) > 50.0D;
            }
        });
        this.goalSelector.addGoal(1, new Goal() {
            @Override
            public boolean canUse() {
                return protectEntity != null && getHealingHerobrine() != null && getHealingHerobrine().isAlive() && distanceTo(getHealingHerobrine()) > (float)10.0D * 0.9F;
            }

            @Override
            public void tick() {
                if (getHealingHerobrine() != null && getHealingHerobrine().isAlive()) {
                    getNavigation().moveTo(getHealingHerobrine(), 2.0D);
                    if (distanceToSqr(getHealingHerobrine()) > 10.0D) {
                        if (getNavigation().isDone()) {
                            getNavigation().moveTo(getHealingHerobrine(), 2.0D);
                        }
                    } else {
                        getNavigation().stop();
                    }
                }
            }

            @Override
            public boolean canContinueToUse() {
                return isHealing() && getHealingHerobrine() != null && getHealingHerobrine().isAlive() && distanceTo(getHealingHerobrine()) > 50.0D;
            }
        });
        CommonGoals.registerGoalForHostileNpc(this);
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D) {
            @Override
            public boolean canUse() {
                return !DangerousReaction.hasDangerousTarget(HerobrineMob.this) && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !DangerousReaction.hasDangerousTarget(HerobrineMob.this) && super.canContinueToUse();
            }
        });
    }

    @Override
    public RigAnimationId getDangerousReactionAnimation(Mob mob) {
        return RigAnimationId.STEP_BACKWARD;
    }

    @Override
    public void afterDangerousReaction(Mob mob, ServerLevel serverLevel) {
        if (this.tickCount % 10 != 0) return;

        new DelayedTask(1) {
            @Override
            public void run() {
                if (!HerobrineMob.this.isAlive() || HerobrineMob.this.isRemoved()) return;

                if (HerobrineMob.this instanceof AegisHerobrineEntity || HerobrineMob.this instanceof SledgehammerHerobrineEntity || HerobrineMob.this instanceof SwordsmanHerobrineEntity || HerobrineMob.this instanceof GlaiveHerobrineEntity || HerobrineMob.this instanceof ReaperHerobrineEntity) {
                    RigAnimationController.play(HerobrineMob.this, RigAnimationId.POINT_LEFT_HAND_MIDDLE);
                    LivingEntity target = HerobrineMob.this.getTarget();
                    Direction dir = target != null
                            ? Direction.getNearest(target.getX() - HerobrineMob.this.getX(), 0.0D, target.getZ() - HerobrineMob.this.getZ())
                            : HerobrineMob.this.getDirection();
                    int dist = 1 + HerobrineMob.this.getRandom().nextInt(3);
                    int rot = HerobrineMob.this.getRandom().nextInt(4);
                    java.util.function.BiFunction<Integer, Integer, int[]> toWorld = DangerousReaction.getIntegerIntegerBiFunction(HerobrineMob.this, rot);
                    int lateral = HerobrineMob.this.getRandom().nextInt(3) - 1;
                    int[] dxz = toWorld.apply(lateral, 0);
                    BlockPos baseXZ = HerobrineMob.this.blockPosition().relative(dir, dist).offset(dxz[0], 0, dxz[1]);
                    int surfaceY = serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, baseXZ).getY();
                    BlockPos spawnPos = new BlockPos(baseXZ.getX(), surfaceY, baseXZ.getZ());

                    LowShadowHerobrineCloneEntity clone = new LowShadowHerobrineCloneEntity(HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get(), serverLevel);
                    clone.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, dir.toYRot(), 0.0F);
                    clone.setRenderPortal(false);
                    clone.setForEscaping(true);
                    clone.setNoAi(true);
                    clone.setPossessedByEntity(HerobrineMob.this);
                    clone.setPossessedByUuid(HerobrineMob.this.getUUID());
                    serverLevel.addFreshEntity(clone);
                }
            }
        };
    }


    public boolean removeWhenFarAway(double d0) {
        return false;
    }

    public double getMyRidingOffset() {
        return -0.35D;
    }

    protected void dropCustomDeathLoot(ServerLevel level, @NotNull DamageSource damagesource, boolean flag) {
        super.dropCustomDeathLoot(level, damagesource, flag);
        this.spawnAtLocation(new ItemStack(Blocks.OBSIDIAN));
    }

    public @NotNull SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return Objects.requireNonNull(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("minecraft", "entity.generic.hurt")));
    }

    public @NotNull SoundEvent getDeathSound() {
        return Objects.requireNonNull(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("minecraft", "entity.generic.death")));
    }

    public boolean causeFallDamage(float f, float f1, @NotNull DamageSource damagesource) {
        return super.causeFallDamage(f, f1, damagesource);
    }

    @Override
    public float getBurstProtectCapRatio() {
        return 0.05F;
    }

    public boolean hurt(@NotNull DamageSource damageSource, float f) {
        if (!damageSource.is(DamageTypes.GENERIC_KILL)
                && !(isElitePhaseTransition() && damageSource.is(DamageTypes.FELL_OUT_OF_WORLD))
                && (hasSpawnProtection() || this.getPersistentData().getBoolean(NBT_SINKING)
                || this.sacrificing || isRealmActivation())) {
            if (this.level() instanceof ServerLevel serverLevel) {
                CommonUtil.damageBlocked(damageSource, this, serverLevel);
            }
            return false;
        }
        if (f > 0 && reactiveDodge != null && reactiveDodge.tryDodge(damageSource)) return false;
        boolean result = super.hurt(damageSource, f);
        if (result && !isElitePhaseTransition()) {
            this.sayHurtSound(this, damageSource);
        }
        return result;
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        boolean result = super.doHurtTarget(target);
        if (result) {
            this.sayAttackSound(this, target);
        }
        return result;
    }

    @Override
    protected void actuallyHurt(@NotNull DamageSource pDamageSource, float pDamageAmount) {
        if (pDamageSource.is(DamageTypes.GENERIC_KILL) || pDamageSource.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            super.actuallyHurt(pDamageSource, pDamageAmount);
            return;
        }

        if (this.isInvulnerableTo(pDamageSource)) {
            return;
        }

        if (pDamageAmount <= 0.0F) {
            return;
        }

        pDamageAmount = this.getDamageAfterArmorAbsorb(pDamageSource, pDamageAmount);
        pDamageAmount = this.getDamageAfterMagicAbsorb(pDamageSource, pDamageAmount);

        float f1 = Math.max(pDamageAmount - this.getAbsorptionAmount(), 0.0F);
        float absorbed = pDamageAmount - f1;
        if (absorbed > 0.0F) {
            this.setAbsorptionAmount(this.getAbsorptionAmount() - absorbed);
            if (this.getAbsorptionAmount() < 0.0F) this.setAbsorptionAmount(0.0F);
        }
        var container = damageContainers.peek();
        if (container == null) container = new DamageContainer(pDamageSource, pDamageAmount);
        container.setNewDamage(f1);
        f1 = CommonHooks.onLivingDamagePre(this, container);
        f1 = this.applyBurstProtection(this, pDamageSource, f1);
        if (f1 > 0 && level() instanceof ServerLevel serverLevel && canBeginElitePhase()
                && getHealth() - f1 <= getMaxHealth() * .5F) {
            getCombatTracker().recordDamage(pDamageSource, f1);
            setHealth(Math.max(1F, getHealth() - f1));
            gameEvent(GameEvent.ENTITY_DAMAGE);
            beginElitePhase(serverLevel);
            return;
        }
        if (f1 <= 0.0F) {
            return;
        }
        this.getCombatTracker().recordDamage(pDamageSource, f1);
        this.setHealth(this.getHealth() - f1);
        this.gameEvent(GameEvent.ENTITY_DAMAGE);
        container.setNewDamage(f1);
        NeoForge.EVENT_BUS.post(new LivingDamageEvent.Post(this, container));
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        swapWeaponCooldown = pCompound.getInt("SwapWeaponCooldown");
        recallTicks = pCompound.getInt("RecallTicks");
        renderPortal = pCompound.getBoolean("RenderPortal");
        neverRecall = pCompound.getBoolean("NeverRecall");
        if (pCompound.contains("GregUUID")) {
            gregUUID = pCompound.getUUID("GregUUID");
        }
        initialSpawn = pCompound.getBoolean("InitialSpawn");
        spawnAnimationEndTick = pCompound.contains("SpawnAnimationEndTick") ? pCompound.getLong("SpawnAnimationEndTick") : -1L;
        spawnAnimationPriorNoAi = pCompound.getBoolean("SpawnAnimationPriorNoAi");
        if (pCompound.hasUUID("ProtectUUID")) {
            protectUUID = pCompound.getUUID("ProtectUUID");
        }
        for (int i = 0; i < BOUND_CLONE_KEYS.length; i++) {
            boundClones[i] = null;
            boundCloneIds[i] = pCompound.hasUUID(BOUND_CLONE_KEYS[i]) ? pCompound.getUUID(BOUND_CLONE_KEYS[i]) : null;
        }
        sacrificing = pCompound.getBoolean("Sacrificing");
        setDodgeCooldown(pCompound.getInt("ReactiveDodgeCooldown"));
        healing = pCompound.getBoolean("Healing");
        sacrificingAnimationCooldown = pCompound.getInt("SacrificingAnimationCooldown");
        int savedState = pCompound.getInt("State");
        boolean legacyForm = !pCompound.contains("CombatFormVersion");
        // Old state 1 was a temporary first-form window, not a completed transformation.
        setState(legacyForm ? (savedState == 2 ? 1 : 0) : savedState);
        elitePhaseUsed = pCompound.getBoolean("ElitePhaseUsed") || getState() == 1 || sacrificing;
        entityData.set(ELITE_PHASE_START, pCompound.contains("ElitePhaseStart") ? pCompound.getLong("ElitePhaseStart") : -1L);
        elitePhasePriorNoAi = pCompound.getBoolean("ElitePhasePriorNoAi");
        elitePhasePriorNoGravity = pCompound.getBoolean("ElitePhasePriorNoGravity");
        elitePhaseVoiceStarted = pCompound.getBoolean("ElitePhaseVoiceStarted");
        elitePhaseHealed = pCompound.getBoolean("ElitePhaseHealed");
        entityData.set(REALM_ACTIVATION_START, pCompound.contains("RealmActivationStart") ? pCompound.getLong("RealmActivationStart") : -1L);
        realmActivationPriorNoAi = pCompound.getBoolean("RealmActivationPriorNoAi");
        realmActivationPriorNoGravity = pCompound.getBoolean("RealmActivationPriorNoGravity");
        realmActivationPriorSilent = pCompound.getBoolean("RealmActivationPriorSilent");
        elitePhaseBaseY = pCompound.contains("ElitePhaseBaseY") ? pCompound.getDouble("ElitePhaseBaseY") : getY();
        healingCooldown = pCompound.getInt("HealingCooldown");
        voiceCooldown = pCompound.getInt("VoiceCooldown");
        if (sacrificing && !isElitePhaseTransition()) {
            // Migrate the removed helper-driven transition onto the current once-only scene.
            entityData.set(ELITE_PHASE_START, level().getGameTime());
            sacrificingAnimationCooldown = ELITE_PHASE_TOTAL_TICKS;
            elitePhasePriorNoAi = false; // The legacy recovery always re-enabled AI.
            elitePhasePriorNoGravity = isNoGravity();
            elitePhaseVoiceStarted = false;
            elitePhaseHealed = false;
            elitePhaseBaseY = getY();
        }
    }

    public void jump() {
        this.jumpFromGround();
        Vec3 motion = this.getDeltaMovement();
        Vec3 forward = this.getForward();
        double strength = new Random().nextDouble(0.2, 0.4);
        this.setDeltaMovement(
                motion.x + forward.x * strength,
                motion.y,
                motion.z + forward.z * strength
        );
        this.hasImpulse = true;
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("SwapWeaponCooldown", this.swapWeaponCooldown);
        pCompound.putInt("RecallTicks", recallTicks);
        pCompound.putBoolean("RenderPortal", renderPortal);
        pCompound.putBoolean("NeverRecall", neverRecall);
        if (gregUUID != null) {
            pCompound.putUUID("GregUUID", gregUUID);
        }
        pCompound.putBoolean("InitialSpawn", initialSpawn);
        if (hasSpawnAnimationLock()) {
            pCompound.putLong("SpawnAnimationEndTick", spawnAnimationEndTick);
            pCompound.putBoolean("SpawnAnimationPriorNoAi", spawnAnimationPriorNoAi);
        }
        if (protectUUID != null) {
            pCompound.putUUID("ProtectUUID", protectUUID);
        }
        for (int i = 0; i < BOUND_CLONE_KEYS.length; i++) {
            if (boundCloneIds[i] != null) pCompound.putUUID(BOUND_CLONE_KEYS[i], boundCloneIds[i]);
        }
        pCompound.putBoolean("Sacrificing", sacrificing);
        pCompound.putBoolean("Healing", healing);
        pCompound.putInt("SacrificingAnimationCooldown", sacrificingAnimationCooldown);
        pCompound.putInt("State", getState());
        pCompound.putInt("ReactiveDodgeCooldown", dodgeCooldown);
        pCompound.putInt("CombatFormVersion", 1);
        pCompound.putBoolean("ElitePhaseUsed", elitePhaseUsed);
        pCompound.putLong("ElitePhaseStart", entityData.get(ELITE_PHASE_START));
        pCompound.putBoolean("ElitePhasePriorNoAi", elitePhasePriorNoAi);
        pCompound.putBoolean("ElitePhasePriorNoGravity", elitePhasePriorNoGravity);
        pCompound.putBoolean("ElitePhaseVoiceStarted", elitePhaseVoiceStarted);
        pCompound.putBoolean("ElitePhaseHealed", elitePhaseHealed);
        pCompound.putDouble("ElitePhaseBaseY", elitePhaseBaseY);
        pCompound.putLong("RealmActivationStart", entityData.get(REALM_ACTIVATION_START));
        pCompound.putBoolean("RealmActivationPriorNoAi", realmActivationPriorNoAi);
        pCompound.putBoolean("RealmActivationPriorNoGravity", realmActivationPriorNoGravity);
        pCompound.putBoolean("RealmActivationPriorSilent", realmActivationPriorSilent);
        pCompound.putInt("HealingCooldown", healingCooldown);
        pCompound.putInt("VoiceCooldown", this.voiceCooldown);
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return new AnyFluidPathNavigation(this, level);
    }

    private void floatOnAnyFluid() {
        BlockPos pos = this.blockPosition();
        FluidState fluidState = this.level().getFluidState(pos);
        if (fluidState.isEmpty()) {
            return;
        }

        CollisionContext collisionContext = CollisionContext.of(this);
        Fluid typeHere = fluidState.getType();
        FluidState above = this.level().getFluidState(pos.above());

        if (collisionContext.isAbove(LiquidBlock.STABLE_SHAPE, pos, true) && above.getType() != typeHere) {
            this.setOnGround(true);

            double surfaceY = pos.getY() + fluidState.getHeight(this.level(), pos);
            double bottomY  = this.getBoundingBox().minY;
            double diff     = surfaceY - bottomY - 0.001D;

            if (diff > 0.0D) {
                Vec3 vel = this.getDeltaMovement();
                this.setDeltaMovement(vel.x, Math.max(vel.y, Math.min(0.2D, diff * 0.2D)), vel.z);
            }
        } else {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5D).add(0.0D, 0.05D, 0.0D));
        }

        this.fallDistance = 0.0F;
    }

    @Override
    public boolean isInWater() {
        FluidState fs = this.level().getFluidState(this.blockPosition());
        if (!fs.isEmpty() && this.canStandOnFluid(fs)) return false;
        return super.isInWater();
    }

    @Override
    public boolean canStandOnFluid(FluidState state) {
        return !state.isEmpty();
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    private void placeObsidianBlockWhenInWater(Block block) {
        BlockPos feet = this.getOnPos();
        if (lastFeetPos == null) lastFeetPos = feet;
        if (!feet.equals(lastFeetPos)) {
            if (!this.level().getBlockState(lastFeetPos).is(block)) {
                FluidState fluidState = this.level().getFluidState(lastFeetPos);
                if (!fluidState.isEmpty()) {
                    int replace = fluidState.isSource()
                            ? (fluidState.is(FluidTags.WATER) ? 1 : (fluidState.is(FluidTags.LAVA) ? 2 : 0))
                            : 0;
                    BlockState state = block.defaultBlockState().setValue(HerobrineObsidianBlock.REPLACE_BY_LIQUID, replace);
                    this.level().setBlockAndUpdate(
                            lastFeetPos,
                            state
                    );
                    BlockEntity blockEntity = this.level().getBlockEntity(lastFeetPos);
                    if (blockEntity instanceof ObsidianBlockEntity obsidianBlockEntity) {
                        obsidianBlockEntity.setOwner(this.getUUID());
                        obsidianBlockEntity.setChanged();
                        this.level().sendBlockUpdated(lastFeetPos, state, state, 3);
                    }
                    if (blockEntity instanceof ShadowObsidianBlockEntity shadowObsidianBlockEntity) {
                        shadowObsidianBlockEntity.setOwner(this.getUUID());
                        shadowObsidianBlockEntity.setChanged();
                        this.level().sendBlockUpdated(lastFeetPos, state, state, 3);
                    }
                    if (blockEntity instanceof CryingObsidianBlockEntity cryingObsidianBlockEntity) {
                        cryingObsidianBlockEntity.setOwner(this.getUUID());
                        cryingObsidianBlockEntity.setChanged();
                        this.level().sendBlockUpdated(lastFeetPos, state, state, 3);
                    }
                }
            }
            lastFeetPos = feet;
        }
    }

    private void playFallAnimation() {
        RigStunController.applyLanding(this);
    }

    private void recoverAfterSacrificing() {
        RigAnimationController.stop(this, RigAnimationId.HEROBRINE_STAGE_CHANGE);
        this.sacrificing = false;
        this.sacrificingAnimationCooldown = 0;
        // Landing captures this policy before applying its brief lock; restore it after the pose.
        this.setNoAi(isElitePhaseTransition() ? elitePhasePriorNoAi : false);
        this.removeAllEffects();
        if (!isRealmActivation()) playFallAnimation();
        if (this instanceof AegisHerobrineEntity) {
            if (AnnoyingLibConfig.TURN_ON_NPC_VOICE.get()) {
                this.playSound(HerobrineVesselsModSounds.ELITE_HEROBRINE_SAY_SECOND_FORM_RELEASE.get(), 0.5F, 1.0F);
            }
            ItemStack enderAegis = new ItemStack(HerobrineVesselsModItems.ENDER_AEGIS.get());
            EnchantmentUtil.enchant(enderAegis, Enchantments.SHARPNESS, 3);
            EnchantmentUtil.enchant(enderAegis, Enchantments.SWEEPING_EDGE, 3);
            EnchantmentUtil.enchant(enderAegis, Enchantments.KNOCKBACK, 3);
            this.setItemInHand(InteractionHand.MAIN_HAND, enderAegis);
        }
        if (this instanceof SwordsmanHerobrineEntity) {
            if (AnnoyingLibConfig.TURN_ON_NPC_VOICE.get()) {
                this.playSound(HerobrineVesselsModSounds.ELITE_HEROBRINE_SAY_SECOND_FORM_RELEASE.get(), 0.5F, 1.0F);
            }
            ItemStack demoniacVoltageReaver = new ItemStack(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER.get());
            EnchantmentUtil.enchant(demoniacVoltageReaver, Enchantments.SHARPNESS, 3);
            EnchantmentUtil.enchant(demoniacVoltageReaver, Enchantments.SWEEPING_EDGE, 3);
            EnchantmentUtil.enchant(demoniacVoltageReaver, Enchantments.KNOCKBACK, 3);
            this.setItemInHand(InteractionHand.MAIN_HAND, demoniacVoltageReaver);
        }
        if (this instanceof SledgehammerHerobrineEntity) {
            if (AnnoyingLibConfig.TURN_ON_NPC_VOICE.get()) {
                this.playSound(HerobrineVesselsModSounds.ELITE_HEROBRINE_SAY_SECOND_FORM_RELEASE.get(), 0.5F, 1.0F);
            }
            ItemStack obsidianSledgehammer = new ItemStack(HerobrineVesselsModItems.OBSIDIAN_SLEDGEHAMMER.get());
            EnchantmentUtil.enchant(obsidianSledgehammer, Enchantments.SHARPNESS, 3);
            EnchantmentUtil.enchant(obsidianSledgehammer, Enchantments.SWEEPING_EDGE, 3);
            EnchantmentUtil.enchant(obsidianSledgehammer, Enchantments.KNOCKBACK, 3);
            this.setItemInHand(InteractionHand.MAIN_HAND, obsidianSledgehammer);
        }
        if (this instanceof GlaiveHerobrineEntity) {
            if (AnnoyingLibConfig.TURN_ON_NPC_VOICE.get()) {
                this.playSound(HerobrineVesselsModSounds.ELITE_HEROBRINE_SAY_SECOND_FORM_RELEASE.get(), 0.5F, 1.0F);
            }
            ItemStack enderGlaive = new ItemStack(HerobrineVesselsModItems.ENDER_GLAIVE.get());
            EnchantmentUtil.enchant(enderGlaive, Enchantments.SHARPNESS, 3);
            EnchantmentUtil.enchant(enderGlaive, Enchantments.SWEEPING_EDGE, 3);
            EnchantmentUtil.enchant(enderGlaive, Enchantments.KNOCKBACK, 3);
            this.setItemInHand(InteractionHand.MAIN_HAND, enderGlaive);
        }
        if (this instanceof ReaperHerobrineEntity reaperHerobrineEntity) {
            if (AnnoyingLibConfig.TURN_ON_NPC_VOICE.get()) {
                this.playSound(HerobrineVesselsModSounds.ELITE_HEROBRINE_SAY_SECOND_FORM_RELEASE.get(), 0.5F, 1.0F);
            }
            ItemStack enderSlayerScythe = new ItemStack(HerobrineVesselsModItems.ENDER_SLAYER_SCYTHE.get());
            EnchantmentUtil.enchant(enderSlayerScythe, Enchantments.SHARPNESS, 3);
            EnchantmentUtil.enchant(enderSlayerScythe, Enchantments.SWEEPING_EDGE, 3);
            EnchantmentUtil.enchant(enderSlayerScythe, Enchantments.KNOCKBACK, 3);
            this.setItemInHand(InteractionHand.MAIN_HAND, enderSlayerScythe);

            reaperHerobrineEntity.requestSecondFormReinforcements();
        }
        if (this instanceof NullEntity nullEntity) {
            if (nullEntity.getNullSwordEntity() != null) {
                ItemStack nullSword = new ItemStack(HerobrineVesselsModItems.NULL_SWORD.get());
                EnchantmentUtil.enchant(nullSword, Enchantments.SHARPNESS, 5);
                EnchantmentUtil.enchant(nullSword, Enchantments.SWEEPING_EDGE, 5);
                nullEntity.getNullSwordEntity().setItemInHand(InteractionHand.MAIN_HAND, nullSword);
            }
            if (nullEntity.getNullAxeEntity() != null) {
                ItemStack nullAxe = new ItemStack(HerobrineVesselsModItems.NULL_AXE.get());
                EnchantmentUtil.enchant(nullAxe, Enchantments.SMITE, 5);
                EnchantmentUtil.enchant(nullAxe, Enchantments.FIRE_ASPECT, 2);
                nullEntity.getNullAxeEntity().setItemInHand(InteractionHand.MAIN_HAND, nullAxe);
            }
            if (nullEntity.getNullPickaxeEntity() != null) {
                ItemStack nullPickaxe = new ItemStack(HerobrineVesselsModItems.NULL_PICKAXE.get());
                EnchantmentUtil.enchant(nullPickaxe, Enchantments.EFFICIENCY, 5);
                EnchantmentUtil.enchant(nullPickaxe, Enchantments.UNBREAKING, 3);
                nullEntity.getNullPickaxeEntity().setItemInHand(InteractionHand.MAIN_HAND, nullPickaxe);
            }
            if (nullEntity.getNullShovelEntity() != null) {
                ItemStack nullShovel = new ItemStack(HerobrineVesselsModItems.NULL_SHOVEL.get());
                EnchantmentUtil.enchant(nullShovel, Enchantments.UNBREAKING, 5);
                EnchantmentUtil.enchant(nullShovel, Enchantments.MENDING, 1);
                nullEntity.getNullShovelEntity().setItemInHand(InteractionHand.MAIN_HAND, nullShovel);
            }
            if (nullEntity.getNullHoeEntity() != null) {
                ItemStack nullHoe = new ItemStack(HerobrineVesselsModItems.NULL_HOE.get());
                EnchantmentUtil.enchant(nullHoe, Enchantments.KNOCKBACK, 5);
                EnchantmentUtil.enchant(nullHoe, Enchantments.EFFICIENCY, 1);
                nullEntity.getNullHoeEntity().setItemInHand(InteractionHand.MAIN_HAND, nullHoe);
            }
        }
        if (this instanceof ShadowHerobrineEntity shadowHerobrineEntity) {
            ItemStack shadowObsidianPillar = new ItemStack(HerobrineVesselsModItems.SHADOW_OBSIDIAN_PILLAR.get());
            EnchantmentUtil.enchant(shadowObsidianPillar, Enchantments.SHARPNESS, 5);
            EnchantmentUtil.enchant(shadowObsidianPillar, Enchantments.SWEEPING_EDGE, 5);
            EnchantmentUtil.enchant(shadowObsidianPillar, Enchantments.KNOCKBACK, 3);
            this.setItemInHand(InteractionHand.MAIN_HAND, shadowObsidianPillar);
            shadowHerobrineEntity.setSummonDarkObCooldown(0);
        }
        this.setState(1);
    }

    /** Equip the permanent second form; the God-fight caller adds its separate silent activation. */
    public void enterRealmSecondForm() {
        this.setState(1);
        this.setNeverRecall(true);
        if (this.getPersistentData().getBoolean("RealmSecondFormEquipped")) return;
        ItemStack weapon = ItemStack.EMPTY;
        if (this instanceof AegisHerobrineEntity) weapon = new ItemStack(HerobrineVesselsModItems.ENDER_AEGIS.get());
        else if (this instanceof SwordsmanHerobrineEntity) weapon = new ItemStack(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER.get());
        else if (this instanceof GlaiveHerobrineEntity) weapon = new ItemStack(HerobrineVesselsModItems.ENDER_GLAIVE.get());
        else if (this instanceof ReaperHerobrineEntity) weapon = new ItemStack(HerobrineVesselsModItems.ENDER_SLAYER_SCYTHE.get());
        else if (this instanceof SledgehammerHerobrineEntity) weapon = new ItemStack(HerobrineVesselsModItems.OBSIDIAN_SLEDGEHAMMER.get());
        else if (this instanceof ShadowHerobrineEntity shadow) {
            weapon = new ItemStack(HerobrineVesselsModItems.SHADOW_OBSIDIAN_PILLAR.get());
            shadow.setSummonDarkObCooldown(0);
        }
        if (!weapon.isEmpty()) {
            EnchantmentUtil.enchant(weapon, Enchantments.SHARPNESS, this instanceof ShadowHerobrineEntity ? 5 : 3);
            EnchantmentUtil.enchant(weapon, Enchantments.SWEEPING_EDGE, this instanceof ShadowHerobrineEntity ? 5 : 3);
            EnchantmentUtil.enchant(weapon, Enchantments.KNOCKBACK, 3);
            ItemStackData.update(weapon, data -> data.putBoolean("SecondForm", true));
            this.setItemInHand(InteractionHand.MAIN_HAND, weapon);
        }
        this.getPersistentData().putBoolean("RealmSecondFormEquipped", true);
    }

    private void recoverAfterHealing() {
        this.setHealingCooldown();
        this.healing = false;
    }

    public boolean canBeAffected(MobEffectInstance mobeffectinstance) {
        return (mobeffectinstance.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL || mobeffectinstance.getEffect() == MobEffects.GLOWING) && super.canBeAffected(mobeffectinstance);
    }

    private void playInitAnimation() {
        if (this instanceof GlaiveHerobrineEntity) {
            this.spinningWeaponInitActive = true;
            RigAnimationController.playHeldPose(this, RigAnimationId.SPINNING_WEAPON);
        } else if (this instanceof TransporterHerobrineCloneEntity) {
            RigAnimationController.play(this, RigAnimationId.PORTAL_SUMMON);
        } else if (!(this instanceof SledgehammerHerobrineEntity)
                && !(this instanceof SwordsmanHerobrineEntity)
                && !(this instanceof AegisHerobrineEntity)
                && !(this instanceof ReaperHerobrineEntity)) {
            int duration = RigAnimationSpecs.get(RigAnimationId.HEROBRINE_ANIMATE).durationTicks();
            spawnAnimationPriorNoAi = isNoAi() && !getPersistentData().getBoolean(NBT_RISING);
            spawnAnimationEndTick = level().getGameTime() + duration;
            RigAnimationController.beginChoreographyPose(this, RigAnimationId.HEROBRINE_ANIMATE, duration);
        }
        this.setNoAi(true);
    }

    public boolean hasSpawnAnimationLock() {
        return spawnAnimationEndTick >= 0;
    }

    public boolean hasSpawnProtection() {
        return hasSpawnAnimationLock() || getPersistentData().getBoolean(NBT_RISING) || ShrineIntro.pending(this);
    }

    @Override
    public boolean allowsRigStun() {
        return !hasSpawnProtection();
    }

    private void tickSpawnAnimationLock() {
        if (!hasSpawnAnimationLock() || level().getGameTime() < spawnAnimationEndTick) return;

        spawnAnimationEndTick = -1L;
        RigAnimationController.endChoreographyPose(this);
        if (!getPersistentData().getBoolean(NBT_RISING) && !getPersistentData().getBoolean(NBT_SINKING)) {
            setNoAi(spawnAnimationPriorNoAi);
        }
    }

    private void tickSpinningWeaponInitAnimation() {
        if (!this.spinningWeaponInitActive) return;

        if (!this.isNoAi() || this.getTarget() != null) {
            this.spinningWeaponInitActive = false;
            RigAnimationController.stop(this,RigAnimationId.SPINNING_WEAPON);
            return;
        }

        if (!RigAnimationController.hasActiveAnimation(this)) {
            RigAnimationController.playHeldPose(this,RigAnimationId.SPINNING_WEAPON);
        }
    }

    @Override
    public void tick() {
        if (!level().isClientSide) {
            if (dodgeCooldown > 0) dodgeCooldown--;
            tickSpawnAnimationLock();
        }
        boolean shrineIntro = ShrineIntro.tick(this);
        if (isElitePhaseTransition() || isRealmActivation()) setDeltaMovement(Vec3.ZERO);
        super.tick();
        if (shrineIntro) {
            ShrineIntro.faceCamera(this);
            return;
        }
        if (isRealmActivation()) {
            if (!level().isClientSide) tickRealmActivation();
            return;
        }
        if (level() instanceof ServerLevel phaseServer) {
            tickElitePhaseLanding();
            if (canBeginElitePhase() && getHealth() <= getMaxHealth() * .5F) beginElitePhase(phaseServer);
            if (isElitePhaseTransition()) { tickElitePhase(phaseServer); return; }
        } else if (isElitePhaseTransition()) return;
        if (this.escapeHoleGoal != null) this.escapeHoleGoal.recoverAfterLoad();
        if (this.escapeHoleGoal != null && this.escapeHoleGoal.shouldForceCancel()) {
            this.escapeHoleGoal.forceCancel();
        }
        this.floatOnAnyFluid();
        this.checkInsideBlocks();
        if (this.level() instanceof ServerLevel serverLevel) {
            this.tickVoiceCooldown();
            if (stunEscapeCooldown > 0) stunEscapeCooldown--;
            if (swapWeaponCooldown > 0) swapWeaponCooldown--;

            if (this.getState() == 1 && this.tickCount % 20 == 0
                    && (this instanceof AegisHerobrineEntity
                    || this instanceof SledgehammerHerobrineEntity
                    || this instanceof SwordsmanHerobrineEntity
                    || this instanceof ReaperHerobrineEntity
                    || this instanceof GlaiveHerobrineEntity)) {
                HerobrineUtil.spawnEliteEffect(this.level(),this.getX(),this.getY(),this.getZ(),this);
            }

            if (this.getState() == 1 && (this instanceof NullEntity || this instanceof ShadowHerobrineEntity)) {
                if (new Random().nextBoolean()) {
                    serverLevel.sendParticles(
                            HerobrineVesselsModParticleTypes.FULL_COWL.get(),
                            this.getX(), this.getY(), this.getZ(),
                            1, 0.3D, 1.2D, 0.3D, 0D
                    );
                }
            }
            if (this.healingCooldown > 0) this.healingCooldown = this.healingCooldown - 1;

            if (this instanceof HerobrineCloneEntity) {
                placeObsidianBlockWhenInWater(HerobrineVesselsModBlocks.OBSIDIAN_BLOCK.get());
            } else if (this instanceof ShadowHerobrineCloneEntity || this instanceof Herobrine7Entity
                    || this instanceof ArmoredHerobrineEntity || this instanceof ShadowHerobrineEntity) {
                placeObsidianBlockWhenInWater(HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_BLOCK.get());
            } else if (!(this instanceof NullEntity)) {
                placeObsidianBlockWhenInWater(HerobrineVesselsModBlocks.CRYING_OBSIDIAN_BLOCK.get());
            }

            if (!(this instanceof NullEntity) && !(this instanceof ShadowHerobrineEntity)
                    && this.hasEffect(MobEffects.DAMAGE_BOOST) && this.hasEffect(MobEffects.MOVEMENT_SPEED)
                    && this.hasEffect(MobEffects.JUMP) && this.hasEffect(MobEffects.DAMAGE_RESISTANCE)) {
                if (new Random().nextBoolean()) {
                    serverLevel.sendParticles(
                            HerobrineVesselsModParticleTypes.FULL_COWL.get(),
                            this.getX(), this.getY(), this.getZ(),
                            1,
                            0.3D, 1.2D, 0.3D,
                            0.0D
                    );
                }
            }

            if (this.tickCount == 1) {
                if (this.renderPortal) {
                    PacketDistributor.sendToPlayersTrackingEntity(this, new ClientboundHerobrinePortalFx(this.getOnPos().getCenter().add(0.0, 2.5, 0.0)));
                    this.renderPortal = false;
                }
                if (this.initialSpawn) {
                    playInitAnimation();
                    this.initialSpawn = false;
                }
            }

            this.tickSpinningWeaponInitAnimation();

            if (!neverRecall && !HerobrineInvasion.isMember(this)) {
                this.recallTicks = this.recallTicks - 1;
                int remaining = this.recallTicks;

                if (remaining == SHINK_TIME_START) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(this, new ClientboundHerobrinePortalFx(new Vec3(this.getX(), this.getY(), this.getZ())));
                    this.playSound(HerobrineVesselsModSounds.PORTAL_NATURAL.get(), 1.0F, 1.0F);
                    HerobrinePortalUtil.sinkIntoGround(serverLevel, this, 0.06);
                }
                if (remaining <= 0) {
                    Objects.requireNonNull(this.level().getServer()).getPlayerList().broadcastSystemMessage(
                            Component.literal(this.getChatName() + " ")
                                    .append(Component.translatable("subtitles.herobrine_vessels.herobrine_retreat")), false);
                    this.discard();
                }
            }

            if (protectEntity == null && protectUUID != null) {
                Entity entity = ((ServerLevel) level()).getEntity(protectUUID);
                if (entity instanceof EliteHerobrineKnockedEntity eliteHerobrineKnockedEntity) {
                    protectEntity = eliteHerobrineKnockedEntity;
                } else {
                    protectEntity = null;
                }
            }
            if (protectEntity != null && !protectEntity.isAlive()) {
                protectEntity = null;
                protectUUID = null;
                this.recallTicks = 41;
            }

            tickBoundClones(serverLevel);
        }
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        if (this.escapeHoleGoal != null) this.escapeHoleGoal.forceCancel();
        if (!level().isClientSide && hasSpawnAnimationLock()) {
            RigAnimationController.endChoreographyPose(this);
        }
        if ((isElitePhaseTransition() || isRealmActivation()) && level() instanceof ServerLevel phaseServer
                && (reason == RemovalReason.KILLED || reason == RemovalReason.DISCARDED)) {
            RigAnimationController.endChoreographyPose(this); cleanupEliteHelpers(phaseServer);
        }
        super.remove(reason);
        if (!level().isClientSide && level() instanceof ServerLevel serverLevel &&
                (reason == RemovalReason.KILLED || reason == RemovalReason.DISCARDED)) {
            HerobrineMobData.get(serverLevel).releaseIfMatches(serverLevel, this.getUUID());
        }
    }

    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor serverLevelAccessor, @NotNull DifficultyInstance difficultyInstance, @NotNull MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        if (mobSpawnType == MobSpawnType.NATURAL || mobSpawnType == MobSpawnType.CHUNK_GENERATION) {
            ServerLevel serverLevel = serverLevelAccessor.getLevel();
            HerobrineMobData herobrineMobData = HerobrineMobData.get(serverLevel);

            if (!herobrineMobData.tryClaim(serverLevel, this.getUUID())) {
                this.discard();
                return null;
            }

            BlockPos blockPos = this.getOnPos();
            int surfaceY = serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos).getY();
            BlockPos spawnPos = new BlockPos(blockPos.getX(), surfaceY, blockPos.getZ());
            this.moveTo(spawnPos, this.getYRot(), this.getXRot());
            this.initialSpawn = false;
        }

        SpawnGroupData returnSpawnGroupData = super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
        this.setLeftHanded(false);
        HerobrineUtil.initialSpawn(serverLevelAccessor, this, recallTicks, mobSpawnType);
        return returnSpawnGroupData;
    }

    public void awardKillScore(@NotNull Entity entity, int i, @NotNull DamageSource damagesource) {
        super.awardKillScore(entity, i, damagesource);
        HerobrineUtil.transformHerobrine(this.level(), this.getX(), this.getY(), this.getZ(), entity, this);
        this.heal(this.getMaxHealth() / 10);
    }
}
