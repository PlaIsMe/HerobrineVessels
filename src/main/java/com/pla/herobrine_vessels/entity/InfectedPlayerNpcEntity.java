package com.pla.herobrine_vessels.entity;

import com.pla.herobrine_vessels.init.HerobrineVesselsModMobEffects;

import com.pla.herobrine_vessels.clazz.FakePlayer;
import com.pla.herobrine_vessels.util.HerobrineUtil;
import com.pla.annoyinglib.util.TeamUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Objects;

public class InfectedPlayerNpcEntity extends FakePlayer {
    public InfectedPlayerNpcEntity(EntityType<? extends InfectedPlayerNpcEntity> type, Level level) {
        super(type, level);
        this.xpReward = 300;
        getAttribute(Attributes.STEP_HEIGHT).setBaseValue(0.6F);
        this.xpReward = 7;
        this.setNoAi(true);
        this.setCustomNameVisible(true);
    }


    protected void registerGoals() {
        this.goalSelector.getAvailableGoals().clear();
        this.targetSelector.getAvailableGoals().clear();
    }


    public double getMyRidingOffset() {
        return -0.35D;
    }

    public @NotNull SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return Objects.requireNonNull(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("minecraft", "entity.generic.hurt")));
    }

    public @NotNull SoundEvent getDeathSound() {
        return Objects.requireNonNull(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("minecraft", "entity.generic.death")));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.addEffect(new MobEffectInstance(HerobrineVesselsModMobEffects.HEROBRINE, 2, 0, false, false));
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, @NotNull DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        String possessedBy = this.getPersistentData().getString("possessed_by");
        switch (possessedBy) {
            case "herobrine_clone" -> HerobrineUtil.dropHerobrineCloneLoot(this.level(), this.getX(), this.getY(), this.getZ());
            case "shadow_herobrine_clone" -> HerobrineUtil.dropShadowHerobrineCloneLoot(this.level(), this.getX(), this.getY(), this.getZ());
            case "low_herobrine_clone", "low_shadow_herobrine_clone" -> HerobrineUtil.dropLowHerobrineCloneLoot(this.level(), this.getX(), this.getY(), this.getZ());
            case "herobrine_7" -> HerobrineUtil.dropHerobrine7Loot(this.level(), this.getX(), this.getY(), this.getZ());
            case "shadow_herobrine" -> HerobrineUtil.dropShadowHerobrineLoot(this.level(), this.getX(), this.getY(), this.getZ());
            case "null" -> HerobrineUtil.dropNullLoot(this.level(), this.getX(), this.getY(), this.getZ());
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            ItemStack itemstack;
            ItemEntity itementity;

            itemstack = this.getItemBySlot(EquipmentSlot.FEET);
            itementity = new ItemEntity(serverLevel, this.getX(), this.getY() + 1.0D, this.getZ(), itemstack);
            itementity.setPickUpDelay(10);
            serverLevel.addFreshEntity(itementity);

            itemstack = this.getItemBySlot(EquipmentSlot.FEET);
            itementity = new ItemEntity(serverLevel, this.getX(), this.getY() + 1.0D, this.getZ(), itemstack);
            itementity.setPickUpDelay(10);
            serverLevel.addFreshEntity(itementity);

            itemstack = this.getItemBySlot(EquipmentSlot.CHEST);
            itementity = new ItemEntity(serverLevel, this.getX(), this.getY() + 1.0D, this.getZ(), itemstack);
            itementity.setPickUpDelay(10);
            serverLevel.addFreshEntity(itementity);

            itemstack = this.getItemBySlot(EquipmentSlot.HEAD);
            itementity = new ItemEntity(serverLevel, this.getX(), this.getY() + 1.0D, this.getZ(), itemstack);
            itementity.setPickUpDelay(10);
            serverLevel.addFreshEntity(itementity);
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor serverLevelAccessor, @NotNull DifficultyInstance difficultyInstance, @NotNull MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        if (!this.level().isClientSide()) {
            TeamUtil.addOrJoinTeam(this, "herobrine");
        }
        return super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(@NotNull Entity other) {}

    @Override
    public void knockback(double strength, double x, double z) {}

    protected void doPush(@NotNull Entity entity) {}

    protected void pushEntities() {}

    public static AttributeSupplier.Builder createAttributes() {
        AttributeSupplier.Builder builder = Mob.createMobAttributes();

        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.26D);
        builder = builder.add(Attributes.MAX_HEALTH, 10.0D);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 1.0D);
        builder = builder.add(Attributes.FOLLOW_RANGE, 32.0D);
        return builder;
    }
}
