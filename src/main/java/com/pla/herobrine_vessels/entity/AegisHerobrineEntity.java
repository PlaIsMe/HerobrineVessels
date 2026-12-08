package com.pla.herobrine_vessels.entity;
import com.pla.herobrine_vessels.world.RealmProgression;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.annoyinglib.compat.CreatureEvolution;
import net.minecraftforge.fml.ModList;

import com.pla.annoyinglib.entity.EnchantedArrowEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;

import com.pla.herobrine_vessels.clazz.VesselBossMob;
import com.pla.herobrine_vessels.util.HerobrineBossBars;
import com.pla.herobrine_vessels.item.EnderAegisItem;
import com.pla.herobrine_vessels.entity.goal.EliteHerobrineSecondFormGoal;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigCombatPolicy;
import com.pla.annoyinglib.rig.RigCriticalUtil;
import com.pla.annoyinglib.rig.RigShieldGuardController;
import com.pla.annoyinglib.rig.RigStunController;
import com.pla.herobrine_vessels.entity.goal.AegisWallGuardGoal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PlayMessages.SpawnEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AegisHerobrineEntity extends VesselBossMob implements RigCombatPolicy {
    private int guardBreakTicks;
    public int getGuardBreakTicks() { return guardBreakTicks; }
    @Override public boolean allowsRigMelee() { return getState() == 1; }
    @Override public boolean allowsRigShieldGuard() { return getState() == 1 && guardBreakTicks == 0; }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GuardBreakTicks", guardBreakTicks);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        guardBreakTicks = Math.max(0, tag.getInt("GuardBreakTicks"));
    }
    public AegisHerobrineEntity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.AEGIS_HEROBRINE.get(), level);
    }

    public AegisHerobrineEntity(EntityType<AegisHerobrineEntity> entitytype, Level level) {
        super(entitytype, level, HerobrineBossBars.AEGIS);
        this.setMaxUpStep(2.0F);
        this.xpReward = 80;
        this.setNoAi(false);
        this.setCustomName(this.getDisplayName());
        this.setCustomNameVisible(true);
        this.setPersistenceRequired();
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(HerobrineVesselsModItems.ENDER_AEGIS.get()));
        this.setChatName(this.getDisplayName().getString());
    }

    @Override
    public @Nullable SoundEvent getAttackVoiceSound() {
        return HerobrineVesselsModSounds.ELITE_HEROBRINE_SAY.get();
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new AegisWallGuardGoal(this));
        this.goalSelector.addGoal(0,new EliteHerobrineSecondFormGoal<>(this,RigAnimationId.AEGIS_HEROBRINE_ULT,aegis -> aegis.getMainHandItem().getItem() instanceof EnderAegisItem));
    }

    /** Permanent second-form shot, shared by the ULT and successful guards. */
    public void fireSecondFormShieldShot() {
        if (this.getState() != 1) return;
        EnderAegisItem.shieldShoot(this.level(),this);
    }

    @Override
    public void tick() {
        if (!level().isClientSide && guardBreakTicks > 0 && !RigStunController.isStunned(this)) guardBreakTicks--;
        super.tick();
        if (isRealmActivation()) return;
        if (!this.level().isClientSide()) {
            if (this.tickCount % 20 == 0) {
                ItemStack itemStack = this.getMainHandItem();
                if (this.getState() == 1) {
                    if (itemStack.getItem() instanceof EnderAegisItem
                            && itemStack.getTag() != null && !itemStack.getTag().getBoolean("SecondForm")) {
                        itemStack.getTag().putBoolean("SecondForm", true);
                    }
                } else {
                    if (itemStack.getItem() instanceof EnderAegisItem
                            && itemStack.getTag() != null && itemStack.getTag().contains("SecondForm")) {
                        itemStack.getTag().remove("SecondForm");
                    }
                }
            }
        }
    }

    public boolean hurt(@NotNull DamageSource damageSource, float f) {
        // Only a successful critical-axe counter opens the directional shield wall.
        if (!level().isClientSide && f > 0 && !isElitePhaseTransition() && !isRealmActivation()
                && !damageSource.is(DamageTypeTags.BYPASSES_SHIELD)
                && damageSource.getDirectEntity() instanceof LivingEntity attacker
                && attacker.getMainHandItem().getItem() instanceof AxeItem
                && RigShieldGuardController.canBlock(this)) {
            Vec3 direction = attacker.position().subtract(position()).normalize();
            if (getViewVector(1).dot(direction) > 0
                    && RigCriticalUtil.isCriticalDamage(this, damageSource) && random.nextFloat() < .20F) {
                RigShieldGuardController.stop(this);
                RigAnimationController.stop(this, RigAnimationId.AEGIS_HEROBRINE_GUARD);
                guardBreakTicks = 60;
                RigStunController.applySuperKnockback(this);
            }
        }
        if (damageSource.is(DamageTypes.FALL)) return false;
        if (damageSource.is(DamageTypes.CACTUS)) return false;
        if (damageSource.is(DamageTypes.WITHER)) return false;
        if (damageSource.is(DamageTypes.DROWN)) return false;
        if (damageSource.is(DamageTypes.WITHER_SKULL)) return false;
        if (damageSource.is(DamageTypes.DRAGON_BREATH)) return false;
        if (!((damageSource.getDirectEntity() instanceof EnchantedArrowEntity))
                && damageSource.getDirectEntity() instanceof AbstractArrow
                && !((ModList.get().isLoaded("creature_evolution") && CreatureEvolution.isBlueDemonThrownTridentEntity(damageSource.getDirectEntity())))) return false;
        return super.hurt(damageSource, f);
    }

    public void die(@NotNull DamageSource damageSource) {
        if (RealmProgression.normalRealmDeath(this)) { super.die(damageSource); return; }
        super.die(damageSource);
        if (this.level() instanceof ServerLevel serverLevel) {
            EliteHerobrineKnockedEntity eliteHerobrineKnockedEntity = new EliteHerobrineKnockedEntity(HerobrineVesselsModEntities.ELITE_HEROBRINE_KNOCKED.get(), serverLevel);
            HerobrineInvasion.inherit(this, eliteHerobrineKnockedEntity);

            eliteHerobrineKnockedEntity.moveTo(this.getX(), this.getY(), this.getZ(), serverLevel.getRandom().nextFloat() * 360.0F, 0.0F);
            eliteHerobrineKnockedEntity.getPersistentData().putString("FromElite", "EnderAegis");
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
