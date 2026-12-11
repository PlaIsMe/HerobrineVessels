package com.pla.herobrine_vessels.entity;

import net.minecraft.server.level.ServerLevel;

import com.pla.herobrine_vessels.init.HerobrineVesselsModMobEffects;

import javax.annotation.Nullable;

import com.pla.herobrine_vessels.util.HerobrineUtil;
import com.pla.annoyinglib.rig.RigStunnableEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.NotNull;

public class InfectedChrisEntity extends PathfinderMob implements RigStunnableEntity {


    public InfectedChrisEntity(EntityType<InfectedChrisEntity> entitytype, Level level) {
        super(entitytype, level);
        getAttribute(Attributes.STEP_HEIGHT).setBaseValue(0.6F);
        this.xpReward = 7;
        this.setNoAi(true);
        this.setCustomName(this.getDisplayName());
        this.setCustomNameVisible(true);
    }


    protected void registerGoals() {
        super.registerGoals();
    }


    public double getMyRidingOffset() {
        return -0.35D;
    }

    public SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("minecraft","entity.generic.hurt"));
    }

    public SoundEvent getDeathSound() {
        return BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("minecraft","entity.generic.death"));
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, @NotNull DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        HerobrineUtil.dropHerobrineChrisLoot(this.level(), this.getX(), this.getY(), this.getZ());
    }

    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor serverLevelAccessor, @NotNull DifficultyInstance difficultyInstance, @NotNull MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawngroupdata) {
        SpawnGroupData returnSpawnGroupData = super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawngroupdata);

        if (!this.level().isClientSide()) {
            this.addEffect(new MobEffectInstance(HerobrineVesselsModMobEffects.HEROBRINE, 3000, 1));
        }
        return returnSpawnGroupData;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.addEffect(new MobEffectInstance(HerobrineVesselsModMobEffects.HEROBRINE, 2, 0, false, false));
        }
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

    public static Builder createAttributes() {
        Builder builder = Mob.createMobAttributes();

        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.26D);
        builder = builder.add(Attributes.MAX_HEALTH, 10.0D);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 1.0D);
        builder = builder.add(Attributes.FOLLOW_RANGE, 32.0D);
        return builder;
    }
}
