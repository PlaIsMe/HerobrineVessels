package com.pla.herobrine_vessels.entity;
import com.pla.herobrine_vessels.world.RealmProgression;
import com.pla.herobrine_vessels.world.VesselsRealm;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.annoyinglib.compat.CreatureEvolution;
import net.minecraftforge.fml.ModList;

import com.pla.annoyinglib.entity.EnchantedArrowEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;

import com.pla.herobrine_vessels.entity.goal.EliteHerobrineSecondFormGoal;
import com.pla.herobrine_vessels.entity.goal.MountOrDismountDragonGoal;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigCombatPolicy;
import com.pla.annoyinglib.entity.goal.KeepPositionGoal;
import com.pla.herobrine_vessels.entity.goal.ReaperCommanderGoal;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.herobrine_vessels.clazz.VesselBossMob;
import com.pla.herobrine_vessels.util.HerobrineBossBars;
import com.pla.annoyinglib.util.TeamUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PlayMessages.SpawnEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;


public class ReaperHerobrineEntity extends VesselBossMob implements RigCombatPolicy {
    @Override public boolean allowsRigMelee() { return getState() == 1; }
    private boolean secondFormReinforcements;
    private int dragonCommandCooldown;
    public int getDragonCommandCooldown() { return dragonCommandCooldown; }
    public void requestSecondFormReinforcements() { secondFormReinforcements = true; }
    private HerobrineDragonEntity thunderHerobrineDragon;
    private UUID thunderHerobrineDragonUUID;
    private HerobrineDragonEntity secondThunderHerobrineDragon;
    private UUID secondThunderHerobrineDragonUUID;
    private HerobrineDragonEntity healingHerobrineDragon;
    private UUID healingHerobrineDragonUUID;
    private boolean spawnDragonInit = false;
    private int dragonSummonCooldown = 0;
    private int pendingDragonSummonType = -1;
    private boolean dragonSummonAnimationStarted;

    private static final int SUMMON_RISE_DURATION_TICKS = 120;
    private static final double SUMMON_UNDERGROUND_DISTANCE = 5.0D;
    private static final double SUMMON_RISE_DISTANCE = 15.0D;

    public ReaperHerobrineEntity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.REAPER_HEROBRINE.get(), level);
    }

    public ReaperHerobrineEntity(EntityType<ReaperHerobrineEntity> entitytype, Level level) {
        super(entitytype, level, HerobrineBossBars.REAPER);
        this.setMaxUpStep(2.0F);
        this.xpReward = 300;
        this.setNoAi(false);
        this.setCustomName(this.getDisplayName());
        this.setCustomNameVisible(true);
        this.setPersistenceRequired();
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(HerobrineVesselsModItems.ENDER_SLAYER_SCYTHE.get()));
        this.setChatName(this.getDisplayName().getString());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(0, new ReaperCommanderGoal(this));
        goalSelector.addGoal(2, new KeepPositionGoal(this, this::canKeepCombatPosition, 8, 12, 1.1D));
        this.goalSelector.addGoal(0, new EliteHerobrineSecondFormGoal<>(
                this,
                ReaperHerobrineEntity::hasAvailableSecondFormDragon,
                ReaperHerobrineEntity::selectAvailableSecondFormDragonAnimation
        ));
        this.goalSelector.addGoal(1, new MountOrDismountDragonGoal(this));
    }

    @Override
    public @Nullable SoundEvent getAttackVoiceSound() {
        return HerobrineVesselsModSounds.ELITE_HEROBRINE_SAY.get();
    }

    public HerobrineDragonEntity getThunderHerobrineDragon() {
        return thunderHerobrineDragon;
    }

    public UUID getThunderHerobrineDragonUUID() {
        return thunderHerobrineDragonUUID;
    }

    public boolean canRideSummonedDragon() {
        return getState() == 1 && !secondFormReinforcements && !isDragonSummonPending();
    }

    public boolean isSecondFormDragonRider() {
        return this.getState() == 1
                && this.isPassenger()
                && this.getVehicle() instanceof HerobrineDragonEntity;
    }

    public HerobrineDragonEntity getSecondThunderHerobrineDragon() {
        return secondThunderHerobrineDragon;
    }

    public UUID getSecondThunderHerobrineDragonUUID() {
        return secondThunderHerobrineDragonUUID;
    }

    public HerobrineDragonEntity getHealingHerobrineDragon() {
        return healingHerobrineDragon;
    }

    public UUID getHealingHerobrineDragonUUID() {
        return healingHerobrineDragonUUID;
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (thunderHerobrineDragonUUID != null) {
            tag.putUUID("ThunderHerobrineDragonUUID", thunderHerobrineDragonUUID);
        }
        if (secondThunderHerobrineDragonUUID != null) {
            tag.putUUID("SecondThunderHerobrineDragonUUID", secondThunderHerobrineDragonUUID);
        }
        if (healingHerobrineDragonUUID != null) {
            tag.putUUID("HealingHerobrineDragonUUID", healingHerobrineDragonUUID);
        }
        tag.putBoolean("SpawnDragonInit", spawnDragonInit);
        tag.putBoolean("SecondFormReinforcements", secondFormReinforcements);
        tag.putInt("DragonCommandCooldown", dragonCommandCooldown);
        tag.putInt("DragonSummonCooldown", dragonSummonCooldown);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("ThunderHerobrineDragonUUID")) {
            thunderHerobrineDragonUUID = tag.getUUID("ThunderHerobrineDragonUUID");
        }
        if (tag.hasUUID("SecondThunderHerobrineDragonUUID")) {
            secondThunderHerobrineDragonUUID = tag.getUUID("SecondThunderHerobrineDragonUUID");
        }
        if (tag.hasUUID("HealingHerobrineDragonUUID")) {
            healingHerobrineDragonUUID = tag.getUUID("HealingHerobrineDragonUUID");
        }
        spawnDragonInit = tag.getBoolean("SpawnDragonInit");
        secondFormReinforcements = tag.getBoolean("SecondFormReinforcements");
        dragonCommandCooldown = Math.max(0, tag.getInt("DragonCommandCooldown"));
        if (secondThunderHerobrineDragonUUID == null && tag.hasUUID("MeteoriteHerobrineDragonUUID"))
            secondThunderHerobrineDragonUUID = tag.getUUID("MeteoriteHerobrineDragonUUID");
        dragonSummonCooldown = tag.contains("DragonSummonCooldown") ? tag.getInt("DragonSummonCooldown") : dragonSummonCooldown;
    }

    // 0: thunder dragon
    // 1: second thunder dragon; 3: phase-completion reinforcement pair
    // 2: healing dragon
    public void summonEnderDragon(int type) {
        if (!(this.level() instanceof ServerLevel) || type < 0 || type > 3) return;
        if (this.pendingDragonSummonType >= 0 || this.isDragonSummonAnimationBusy()) return;

        if (getState() == 0 && type != 0) return;
        this.pendingDragonSummonType = type;
        this.getNavigation().stop();
        this.setAggressive(false);
        this.playSound(HerobrineVesselsModSounds.REAPER_SUMMON.get(), 2.0F, 1.0F);

        this.playDragonSummonAnimation();
        if (!this.isDragonSummonAnimationPlaying()) {
            this.pendingDragonSummonType = -1;
            this.finishDragonSummonAnimation();
            return;
        }
        this.dragonSummonAnimationStarted = true;
    }

    /** Animation backend hooks; compatibility mods can replace playback and ownership checks. */
    public boolean isDragonSummonAnimationBusy() {
        return RigAnimationController.hasActiveAnimation(this);
    }

    public void playDragonSummonAnimation() {
        RigAnimationController.play(this, RigAnimationSpecs.get(RigAnimationId.REAPER_HEROBRINE_ULT), this.getTarget());
        if (this.isDragonSummonAnimationPlaying()) {
            RigAnimationController.lockProfileAttacksFor(this, RigAnimationId.REAPER_HEROBRINE_ULT);
        }
    }

    public boolean isDragonSummonAnimationPlaying() {
        return RigAnimationController.getActiveAnimationId(this) == RigAnimationId.REAPER_HEROBRINE_ULT;
    }

    /** Releases replacement-backend locks after completion, interruption, or failed playback. */
    public void finishDragonSummonAnimation() {
    }

    public boolean isDragonSummonPending() {
        return this.pendingDragonSummonType >= 0;
    }

    /** Called by the active animation backend's summon event. */
    public void completePendingDragonSummon() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        if (this.pendingDragonSummonType < 0) return;
        if (!this.isDragonSummonAnimationPlaying()) return;

        int type = this.pendingDragonSummonType;
        this.pendingDragonSummonType = -1;
        if (type == 3) {
            boolean second = summonIntoSlot(serverLevel, 1);
            boolean healer = summonIntoSlot(serverLevel, 2);
            secondFormReinforcements = !(second && healer);
        } else {
            summonIntoSlot(serverLevel, type);
        }
    }

    private boolean summonIntoSlot(ServerLevel serverLevel, int type) {
        if (type == 0 && thunderHerobrineDragonUUID != null
                || type == 1 && secondThunderHerobrineDragonUUID != null
                || type == 2 && healingHerobrineDragonUUID != null) return true;
        HerobrineDragonEntity dragon = spawnSummonedDragon(serverLevel, type);
        if (dragon == null) { dragonSummonCooldown = 200; return false; }
        if (type == 0) {
            thunderHerobrineDragonUUID = dragon.getUUID(); thunderHerobrineDragon = dragon;
        } else if (type == 1) {
            secondThunderHerobrineDragonUUID = dragon.getUUID(); secondThunderHerobrineDragon = dragon;
        } else {
            healingHerobrineDragonUUID = dragon.getUUID(); healingHerobrineDragon = dragon;
            respawnHealingCrystal();
        }
        return true;
    }

    @Nullable
    private HerobrineDragonEntity spawnSummonedDragon(ServerLevel serverLevel, int slot) {
        if (!this.isAlive()) return null;

        HerobrineDragonEntity dragon = new HerobrineDragonEntity(HerobrineVesselsModEntities.HEROBRINE_DRAGON.get(), serverLevel);
        Vec3 spawnPos = findSummonSpawnPos(serverLevel).add(slot == 1 ? -5 : slot == 2 ? 5 : 0, 0, 0);
        dragon.setPos(spawnPos);
        dragon.setYRot(this.getYRot());
        dragon.setYHeadRot(this.getYRot());
        dragon.setYBodyRot(this.getYRot());
        dragon.setXRot(-85.0F);
        dragon.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(BlockPos.containing(spawnPos)), MobSpawnType.MOB_SUMMONED, null, null);
        dragon.setPos(spawnPos);
        dragon.setYRot(this.getYRot());
        dragon.setYHeadRot(this.getYRot());
        dragon.setYBodyRot(this.getYRot());
        dragon.setXRot(-85.0F);
        dragon.setPersistenceRequired();
        dragon.setSummoner(this);
        dragon.setSummonerUUID(this.getUUID());
        dragon.startSummonRise(findSummonRiseTarget(serverLevel, dragon).add(spawnPos.x - getX(), 0, 0), SUMMON_RISE_DURATION_TICKS, this.getY());

        if (getPersistentData().hasUUID(RealmProgression.ENCOUNTER)) {
            dragon.getPersistentData().putUUID(RealmProgression.ENCOUNTER, getPersistentData().getUUID(RealmProgression.ENCOUNTER));
        }
        if (!serverLevel.addFreshEntity(dragon)) return null;
        TeamUtil.addOrJoinTeam(dragon, "herobrine");
        return dragon;
    }

    private Vec3 findSummonSpawnPos(ServerLevel serverLevel) {
        // The dream removes mobs beneath the mirror. Start the rise at its surface.
        double minY = serverLevel.dimension() == VesselsRealm.KEY
                ? VesselsRealm.FLOOR_Y : serverLevel.getMinBuildHeight() + 2.0D;
        double y = Mth.clamp(
                this.getY() - SUMMON_UNDERGROUND_DISTANCE,
                minY,
                serverLevel.getMaxBuildHeight() - 8.0D
        );
        return new Vec3(this.getX(), y, this.getZ());
    }

    private Vec3 findSummonRiseTarget(ServerLevel serverLevel, HerobrineDragonEntity dragon) {
        double minY = serverLevel.getMinBuildHeight() + 6.0D;
        double maxY = serverLevel.getMaxBuildHeight() - 6.0D;

        if (serverLevel.dimensionType().hasCeiling()) {
            BlockPos column = BlockPos.containing(this.getX(), 0.0D, this.getZ());
            int roofAirY = serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column).getY();
            maxY = Math.min(maxY, roofAirY - dragon.getBbHeight() - 2.0D);
        }

        if (maxY < minY) maxY = minY;

        double desiredY = Mth.clamp(this.getY() + SUMMON_RISE_DISTANCE, minY, maxY);
        int start = Mth.floor(desiredY);
        int end = Mth.floor(Math.max(minY, this.getY() + 8.0D));

        for (int y = start; y >= end; y--) {
            if (canDragonFitAt(serverLevel, dragon, this.getX(), y, this.getZ())) {
                return new Vec3(this.getX(), y, this.getZ());
            }
        }

        return new Vec3(this.getX(), desiredY, this.getZ());
    }

    private static boolean canDragonFitAt(ServerLevel serverLevel, HerobrineDragonEntity dragon, double x, double y, double z) {
        AABB movedBox = dragon.getBoundingBox().move(
                x - dragon.getX(),
                y - dragon.getY(),
                z - dragon.getZ()
        );
        return serverLevel.noCollision(dragon, movedBox) && !serverLevel.containsAnyLiquid(movedBox);
    }

    public boolean hasAvailableSecondFormDragon() {
        return isThunderDragonAvailable() || isSecondThunderDragonAvailable() || isHealingDragonAvailable();
    }

    @Nullable
    public RigAnimationId selectAvailableSecondFormDragonAnimation() {
        List<RigAnimationId> available = new ArrayList<>(3);
        if (dragonCommandCooldown == 0 && (isThunderDragonAvailable() || isSecondThunderDragonAvailable())) available.add(RigAnimationId.POINT_LEFT_HAND_TOWARD);
        if (isHealingDragonAvailable()) available.add(RigAnimationId.POINT_LEFT_HAND_MIDDLE);
        return available.isEmpty() ? null : available.get(this.getRandom().nextInt(available.size()));
    }

    public boolean isThunderDragonAvailable() {
        return isCommandDragonAvailable(this.thunderHerobrineDragon);
    }

    public boolean isSecondThunderDragonAvailable() {
        return isCommandDragonAvailable(this.secondThunderHerobrineDragon);
    }

    public boolean isHealingDragonAvailable() {
        return this.healingHerobrineDragon != null
                && this.healingHerobrineDragon.isAlive()
                && !this.healingHerobrineDragon.isRemoved()
                && this.healingHerobrineDragon.getPassengers().isEmpty();
    }

    private boolean isCommandDragonAvailable(HerobrineDragonEntity dragon) {
        if (dragon == null || !dragon.isAlive() || dragon.isRemoved()) {
            return false;
        }

        /*
         * Once Reaper is already riding a summoned dragon in second form, the recall
         * system must not disable his dragon-command attacks. A stale recallActive
         * flag is only relevant while recalling/landing before the mount completes.
         */
        return this.isSecondFormDragonRider() || !dragon.isRecallActive();
    }

    public void castThunderFromSecondForm() {
        if (!(level() instanceof ServerLevel) || dragonCommandCooldown > 0) return;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;
        List<HerobrineDragonEntity> ready = new ArrayList<>(2);
        if (isThunderDragonAvailable()) ready.add(thunderHerobrineDragon);
        if (getState() == 1 && isSecondThunderDragonAvailable()) ready.add(secondThunderHerobrineDragon);
        if (ready.isEmpty()) return;
        playSound(HerobrineVesselsModSounds.REAPER_FIRE.get(), 1, 1);
        for (HerobrineDragonEntity dragon : ready) dragon.shootThunderBreathAtTarget(target);
        dragonCommandCooldown = 200 + random.nextInt(201);
    }

    public void respawnHealingCrystalFromSecondForm() {
        if (!(this.level() instanceof ServerLevel) || this.getState() != 1 || !isHealingDragonAvailable()) return;
        respawnHealingCrystal();
    }

    private void respawnHealingCrystal() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        if (this.healingHerobrineDragon == null || !this.healingHerobrineDragon.isAlive()
                || !this.healingHerobrineDragon.getPassengers().isEmpty()) return;

        EndCrystal endCrystal = new EndCrystal(EntityType.END_CRYSTAL, serverLevel);
        endCrystal.moveTo(this.healingHerobrineDragon.getX(), this.healingHerobrineDragon.getY(), this.healingHerobrineDragon.getZ());
        serverLevel.addFreshEntity(endCrystal);
        endCrystal.startRiding(this.healingHerobrineDragon, true);
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (isRealmActivation()) return;
        if (isElitePhaseTransition()) return;
        if (!level().isClientSide) {
            if (dragonCommandCooldown > 0) dragonCommandCooldown--;
            if (this.dragonSummonAnimationStarted && !this.isDragonSummonAnimationPlaying()) {
                this.dragonSummonAnimationStarted = false;
                this.finishDragonSummonAnimation();
            }
            // Reaper is only allowed to remain mounted during full second form.
            if (this.isPassenger()
                    && this.getVehicle() instanceof HerobrineDragonEntity
                    && !this.canRideSummonedDragon()) {
                this.stopRiding();
            }

            // Do not permanently consume the init summon flag just because another rig
            // animation (or a stun) happened to be active on Reaper's first server tick.
            // Keep retrying until the thunder summon request actually owns the ULT.
            if (!spawnDragonInit) {
                if (thunderHerobrineDragon != null || thunderHerobrineDragonUUID != null) {
                    this.spawnDragonInit = true;
                } else {
                    summonEnderDragon(0);
                    if (this.pendingDragonSummonType == 0
                            && this.isDragonSummonAnimationPlaying()) {
                        this.spawnDragonInit = true;
                    }
                }
            }

            // A pending request normally resolves at the ULT tick-22 hook. If another
            // system ever interrupts/replaces the ULT first, release the request so the
            // normal dragon progression logic can retry instead of becoming stuck forever.
            if (this.pendingDragonSummonType >= 0
                    && !this.isDragonSummonAnimationPlaying()) {
                this.pendingDragonSummonType = -1;
            }

            if (getState() == 1 && secondFormReinforcements && !isNoAi()) summonEnderDragon(3);
            if (dragonSummonCooldown <= 0) {
                if (getState() == 1 && secondFormReinforcements) {
                    summonEnderDragon(3);
                } else if (thunderHerobrineDragon == null && thunderHerobrineDragonUUID == null) {
                    summonEnderDragon(0);
                } else if (getState() == 1 && secondThunderHerobrineDragon == null && secondThunderHerobrineDragonUUID == null) {
                    summonEnderDragon(1);
                } else if (getState() == 1 && healingHerobrineDragon == null && healingHerobrineDragonUUID == null) {
                    summonEnderDragon(2);
                }
            } else {
                dragonSummonCooldown--;
            }

            if (thunderHerobrineDragon == null && thunderHerobrineDragonUUID != null) {
                Entity entity = ((ServerLevel) level()).getEntity(thunderHerobrineDragonUUID);
                if (entity instanceof HerobrineDragonEntity dragon) {
                    thunderHerobrineDragon = dragon;
                } else {
                    thunderHerobrineDragon = null;
                }
            }

            if (secondThunderHerobrineDragon == null && secondThunderHerobrineDragonUUID != null) {
                Entity entity = ((ServerLevel) level()).getEntity(secondThunderHerobrineDragonUUID);
                if (entity instanceof HerobrineDragonEntity dragon) {
                    secondThunderHerobrineDragon = dragon;
                } else {
                    secondThunderHerobrineDragon = null;
                }
            }

            if (healingHerobrineDragon == null && healingHerobrineDragonUUID != null) {
                Entity entity = ((ServerLevel) level()).getEntity(healingHerobrineDragonUUID);
                if (entity instanceof HerobrineDragonEntity dragon) {
                    healingHerobrineDragon = dragon;
                } else {
                    healingHerobrineDragon = null;
                }
            }

            if (thunderHerobrineDragon != null && !thunderHerobrineDragon.isAlive()) {
                thunderHerobrineDragon = null;
                thunderHerobrineDragonUUID = null;
                if (dragonSummonCooldown == 0) {
                    if (this.getState() == 0) {
                        dragonSummonCooldown = new Random().nextInt(4800, 7200);
                    } else if (this.getState() == 1) {
                        dragonSummonCooldown = new Random().nextInt(2400, 4800);
                    }
                }
            }

            if (secondThunderHerobrineDragon != null && !secondThunderHerobrineDragon.isAlive()) {
                secondThunderHerobrineDragon = null;
                secondThunderHerobrineDragonUUID = null;
                if (dragonSummonCooldown == 0) {
                    if (this.getState() == 0) {
                        dragonSummonCooldown = new Random().nextInt(4800, 7200);
                    } else if (this.getState() == 1) {
                        dragonSummonCooldown = new Random().nextInt(2400, 4800);
                    }
                }
            }

            if (healingHerobrineDragon != null && !healingHerobrineDragon.isAlive()) {
                healingHerobrineDragon = null;
                healingHerobrineDragonUUID = null;

                if (dragonSummonCooldown == 0) {
                    if (this.getState() == 0) {
                        dragonSummonCooldown = new Random().nextInt(4800, 7200);
                    } else if (this.getState() == 1) {
                        dragonSummonCooldown = new Random().nextInt(2400, 4800);
                    }
                }
            }

        }
    }

    public boolean hurt(@NotNull DamageSource damagesource, float f) {
        if (damagesource.is(DamageTypes.FALL)) return false;
        if (damagesource.is(DamageTypes.CACTUS)) return false;
        if (damagesource.is(DamageTypes.WITHER)) return false;
        if (damagesource.is(DamageTypes.DROWN)) return false;
        if (damagesource.is(DamageTypes.WITHER_SKULL)) return false;
        if (damagesource.is(DamageTypes.DRAGON_BREATH)) return false;
        if (!((damagesource.getDirectEntity() instanceof EnchantedArrowEntity))
                && damagesource.getDirectEntity() instanceof AbstractArrow
                && !((ModList.get().isLoaded("creature_evolution") && CreatureEvolution.isBlueDemonThrownTridentEntity(damagesource.getDirectEntity())))) return false;
        return super.hurt(damagesource, f);
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        if (this.thunderHerobrineDragon != null) {
            this.thunderHerobrineDragon.kill();
            this.thunderHerobrineDragon = null;
            this.thunderHerobrineDragonUUID = null;
        }
        if (this.secondThunderHerobrineDragon != null) {
            this.secondThunderHerobrineDragon.kill();
            this.secondThunderHerobrineDragon = null;
            this.secondThunderHerobrineDragonUUID = null;
        }
        if (this.healingHerobrineDragon != null) {
            this.healingHerobrineDragon.kill();
            this.healingHerobrineDragon = null;
            this.healingHerobrineDragonUUID = null;
        }
        super.remove(reason);
    }

    public void die(@NotNull DamageSource damageSource) {
        if (RealmProgression.normalRealmDeath(this)) { super.die(damageSource); return; }
        super.die(damageSource);
        if (this.level() instanceof ServerLevel serverLevel) {
            EliteHerobrineKnockedEntity eliteHerobrineKnockedEntity = new EliteHerobrineKnockedEntity(HerobrineVesselsModEntities.ELITE_HEROBRINE_KNOCKED.get(), serverLevel);
            HerobrineInvasion.inherit(this, eliteHerobrineKnockedEntity);

            eliteHerobrineKnockedEntity.moveTo(this.getX(), this.getY(), this.getZ(), serverLevel.getRandom().nextFloat() * 360.0F, 0.0F);
            eliteHerobrineKnockedEntity.getPersistentData().putString("FromElite", "EnderSlayerScythe");
            eliteHerobrineKnockedEntity.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(eliteHerobrineKnockedEntity.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            this.remove(RemovalReason.KILLED);
            serverLevel.addFreshEntity(eliteHerobrineKnockedEntity);

            if (this.getGregUUID() != null) {
                Entity entity = serverLevel.getEntity(this.getGregUUID());
                if (entity instanceof HerobrineGregEntity herobrineGregEntity && entity.isAlive()) {
                    herobrineGregEntity.requestProtect(eliteHerobrineKnockedEntity.getUUID(), eliteHerobrineKnockedEntity);
                }
            }
        }
    }

    public static Builder addEpicFightAttributes(Builder builder) {


        return builder;
    }

    public static Builder createAttributes() {
        Builder builder = Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 250.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.45D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
        return addEpicFightAttributes(builder);
    }
}
