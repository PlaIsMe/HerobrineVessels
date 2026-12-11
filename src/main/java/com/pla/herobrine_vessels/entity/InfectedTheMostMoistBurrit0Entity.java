package com.pla.herobrine_vessels.entity;

import com.pla.annoyinglib.config.AnnoyingLibConfig;
import com.pla.annoyinglib.speech.MobSpeech;

import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.init.HerobrineVesselsModMobEffects;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;

import javax.annotation.Nullable;

import com.pla.annoyinglib.init.*;
import com.pla.herobrine_vessels.util.HerobrineUtil;
import com.pla.annoyinglib.util.TeamUtil;
import com.pla.annoyinglib.rig.RigStunnableEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages.SpawnEntity;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public class InfectedTheMostMoistBurrit0Entity extends PathfinderMob implements RigStunnableEntity {
    private static final int SPAWN_VOICE_TICKS = 276; // Original 13.752-second clip at pitch 1.
    private boolean initialSpawn = false;
    public InfectedTheMostMoistBurrit0Entity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.INFECTED_THEMOSTMOISTBURRIT0.get(), level);
    }

    public InfectedTheMostMoistBurrit0Entity(EntityType<InfectedTheMostMoistBurrit0Entity> entitytype, Level level) {
        super(entitytype, level);
        this.setMaxUpStep(0.6F);
        this.xpReward = 0;
        this.setNoAi(true);
        this.setCustomName(this.getDisplayName());
        this.setCustomNameVisible(true);
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(HerobrineVesselsModItems.BROKEN_DIAMOND_HELMET.get()));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(HerobrineVesselsModItems.BROKEN_DIAMOND_CHESTPLATE.get()));
    }

    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public @NotNull MobType getMobType() {
        return MobType.UNDEFINED;
    }

    public double getMyRidingOffset() {
        return -0.35D;
    }

    public SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.fromNamespaceAndPath("minecraft","entity.generic.hurt"));
    }

    public SoundEvent getDeathSound() {
        return ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.fromNamespaceAndPath("minecraft","entity.generic.death"));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel)) return;
        if (this.tickCount == 1 && !this.initialSpawn) {
            if (!isSilent() && AnnoyingLibConfig.TURN_ON_NPC_VOICE.get()) {
                ResourceLocation voice = HerobrineVesselsModSounds.INFECTED_THE_MOSTMOISTBURRIT0_SAY_ON_SPAWN.getId();
                MobSpeech.play(this, voice, voice, SPAWN_VOICE_TICKS, 0.5F, 1.0F);
            }
            this.initialSpawn = true;
        }
        this.addEffect(new MobEffectInstance(HerobrineVesselsModMobEffects.HEROBRINE.get(), 2, 0, false, false));
    }

    @Override
    protected void dropCustomDeathLoot(@NotNull DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        HerobrineUtil.dropArmoredHerobrineLoot(this.level(), this.getX(), this.getY(), this.getZ());
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("InitialSpawn", this.initialSpawn);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.initialSpawn = tag.getBoolean("InitialSpawn");
    }

    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor serverLevelAccessor, @NotNull DifficultyInstance difficultyInstance, @NotNull MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag compoundTag) {
        if (!this.level().isClientSide()) {
            TeamUtil.addOrJoinTeam(this, "herobrine");
        }
        return super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData, compoundTag);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(@NotNull Entity other) {}

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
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
