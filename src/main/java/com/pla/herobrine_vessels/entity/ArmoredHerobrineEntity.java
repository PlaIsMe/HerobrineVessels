package com.pla.herobrine_vessels.entity;
import com.pla.herobrine_vessels.world.RealmProgression;
import com.pla.herobrine_vessels.util.HerobrineTransformation;
import com.pla.annoyinglib.compat.VillagerKingdom;
import com.pla.annoyinglib.compat.MobSupremacy;
import net.minecraftforge.fml.ModList;

import com.pla.annoyinglib.config.AnnoyingLibConfig;

import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;

import com.pla.annoyinglib.clazz.Difficulty;
import com.pla.annoyinglib.clazz.RollItemUser;
import com.pla.herobrine_vessels.entity.goal.ArmoredHerobrineArmorGoal;
import com.pla.herobrine_vessels.item.HerobrineObsidianArmorCharge;
import com.pla.herobrine_vessels.item.ShadowObsidianSwordItem;
import com.pla.herobrine_vessels.spawnhandler.HerobrineMobData;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.annoyinglib.util.ProgressionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.network.PlayMessages.SpawnEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

public class ArmoredHerobrineEntity extends HerobrineMob implements RollItemUser {
    public ArmoredHerobrineEntity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.ARMORED_HEROBRINE.get(), level);
    }

    public ArmoredHerobrineEntity(EntityType<ArmoredHerobrineEntity> entitytype, Level level) {
        super(entitytype, level);
        this.setMaxUpStep(2.0F);
        this.xpReward = 60;
        this.setNoAi(false);
        this.setCustomName(this.getDisplayName());
        this.setCustomNameVisible(true);
        this.setPersistenceRequired();
        ItemStack helmet = new ItemStack(HerobrineVesselsModItems.HEROBRINE_OBSIDIAN_DIAMOND_HELMET.get());
        ItemStack chestplate = new ItemStack(HerobrineVesselsModItems.HEROBRINE_OBSIDIAN_DIAMOND_CHESTPLATE.get());
        HerobrineObsidianArmorCharge.setForcedPurpleFoil(helmet, true);
        HerobrineObsidianArmorCharge.setForcedPurpleFoil(chestplate, true);
        this.setItemSlot(EquipmentSlot.HEAD, helmet);
        this.setItemSlot(EquipmentSlot.CHEST, chestplate);
        this.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(HerobrineVesselsModItems.SHADOW_OBSIDIAN_SWORD.get()));
        this.setChatName(this.getDisplayName().getString());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new ArmoredHerobrineArmorGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        keepObsidianArmorPurple(this.getItemBySlot(EquipmentSlot.HEAD));
        keepObsidianArmorPurple(this.getItemBySlot(EquipmentSlot.CHEST));
    }

    private static void keepObsidianArmorPurple(ItemStack stack) {
        if (HerobrineObsidianArmorCharge.isObsidianArmor(stack) && !HerobrineObsidianArmorCharge.hasForcedPurpleFoil(stack)) HerobrineObsidianArmorCharge.setForcedPurpleFoil(stack, true);
    }

    public boolean hurt(@NotNull DamageSource damagesource, float f) {
        if (damagesource.is(DamageTypes.FALL)) return false;
        if (damagesource.is(DamageTypes.CACTUS)) return false;
        if (damagesource.is(DamageTypes.WITHER)) return false;
        if (damagesource.is(DamageTypes.DROWN)) return false;
        if (damagesource.is(DamageTypes.WITHER_SKULL)) return false;
        if (damagesource.is(DamageTypes.DRAGON_BREATH)) return false;
        if (!((ModList.get().isLoaded("villager_kingdom") && VillagerKingdom.isEnchantedArrowEntity(damagesource.getDirectEntity())))
                && damagesource.getDirectEntity() instanceof AbstractArrow
                && !((ModList.get().isLoaded("mob_supremacy") && MobSupremacy.isBlueDemonThrownTridentEntity(damagesource.getDirectEntity())))) return false;
        return super.hurt(damagesource, f);
    }

    @Override
    public boolean canRollItem() {
        LivingEntity target = this.getTarget();
        return target != null
                && target.isAlive()
                && this.getSwapWeaponCooldown() == 0;
    }

    @Override
    public void rollItem() {
        super.rollItem();
        ItemStack offHand = this.getOffhandItem();
        if (offHand.getItem() instanceof ShadowObsidianSwordItem) {
            this.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        } else {
            this.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(HerobrineVesselsModItems.SHADOW_OBSIDIAN_SWORD.get()));
        }
    }

    @Override
    public @Nullable SoundEvent getAttackVoiceSound() {
        if (new Random().nextFloat() <= 0.2F) {
            return HerobrineVesselsModSounds.ARMORED_HEROBRINE_SAY.get();
        } else {
            return HerobrineVesselsModSounds.HEROBRINE_CLONE_SAY.get();
        }
    }

    @Override
    public @Nullable SoundEvent getHurtVoiceSound() {
        return HerobrineVesselsModSounds.HEROBRINE_CLONE_SAY_ON_HURT.get();
    }

    public void die(@NotNull DamageSource damagesource) {
        if (RealmProgression.normalRealmDeath(this)) { super.die(damagesource); return; }
        super.die(damagesource);
        if (this.level() instanceof ServerLevel serverLevel) {
            if (AnnoyingLibConfig.TURN_ON_NPC_VOICE.get()) {
                this.playSound(HerobrineVesselsModSounds.ARMORED_HEROBRINE_SAY_ON_DEATH.get(), 0.5F, 1.0F);
            }
            InfectedTheMostMoistBurrit0Entity infectedTheMostMoistBurrit0Entity = new InfectedTheMostMoistBurrit0Entity(HerobrineVesselsModEntities.INFECTED_THEMOSTMOISTBURRIT0.get(), serverLevel);

            infectedTheMostMoistBurrit0Entity.moveTo(this.getX(), this.getY(), this.getZ(), serverLevel.getRandom().nextFloat() * 360.0F, 0.0F);
            infectedTheMostMoistBurrit0Entity.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(infectedTheMostMoistBurrit0Entity.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            HerobrineTransformation.begin(this, infectedTheMostMoistBurrit0Entity);
            this.setInvisible(true);
            this.remove(RemovalReason.KILLED);
            serverLevel.addFreshEntity(infectedTheMostMoistBurrit0Entity);
        }
    }

    public static boolean canSpawn(EntityType<ArmoredHerobrineEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos position, RandomSource random) {
        ServerLevel serverLevel = level.getLevel();
        if (HerobrineMobData.get(serverLevel).isOccupied(serverLevel)) {
            return false;
        }
        if (!serverLevel.isNight()) {
            return false;
        }
        return ProgressionUtil.isAtLeastDifficulty(Difficulty.MEDIUM) && Monster.checkMonsterSpawnRules(entityType, level, spawnType, position, random);
    }

    public static Builder addEpicFightAttributes(Builder builder) {
//      ADD THIS CODE IN AV_EFM
//        return builder.add(EpicFightAttributes.IMPACT.get(), 4.0D)
//                .add(EpicFightAttributes.ARMOR_NEGATION.get(), 10.0D)
//                .add(EpicFightAttributes.STUN_ARMOR.get(), 20.0D)
//                .add(EpicFightAttributes.MAX_STRIKES.get(), 100.0D)
//                .add(EpicFightAttributes.MAX_STAMINA.get(), 60.0D)
//                .add(EpicFightAttributes.STAMINA_REGEN.get(), 1.5D);

        return builder;
    }

    public static Builder createAttributes() {
        Builder builder = Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.45D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
        return addEpicFightAttributes(builder);
    }
}
