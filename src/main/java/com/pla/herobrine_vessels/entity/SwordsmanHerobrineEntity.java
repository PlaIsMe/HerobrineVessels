package com.pla.herobrine_vessels.entity;
import com.pla.herobrine_vessels.world.RealmProgression;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.annoyinglib.compat.VillagerKingdom;
import com.pla.annoyinglib.compat.MobSupremacy;
import net.minecraftforge.fml.ModList;

import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;

import com.pla.herobrine_vessels.entity.goal.EliteHerobrineSecondFormGoal;
import com.pla.herobrine_vessels.item.DemoniacVoltageReaverItem;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PlayMessages.SpawnEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SwordsmanHerobrineEntity extends HerobrineMob {
    private boolean snakeStateSanitizedAfterLoad;

    public SwordsmanHerobrineEntity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.SWORDSMAN_HEROBRINE.get(), level);
    }

    public SwordsmanHerobrineEntity(EntityType<SwordsmanHerobrineEntity> entitytype, Level level) {
        super(entitytype, level);
        this.setMaxUpStep(2.0F);
        this.xpReward = 80;
        this.setNoAi(false);
        this.setCustomName(this.getDisplayName());
        this.setCustomNameVisible(true);
        this.setPersistenceRequired();
        ItemStack sword = new ItemStack(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER.get());
        this.setItemSlot(EquipmentSlot.MAINHAND, sword);
        this.setChatName(this.getDisplayName().getString());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new EliteHerobrineSecondFormGoal<>(this, RigAnimationId.SWORDSMAN_HEROBRINE_ULT, RigAnimationId.SWORDSMAN_HEROBRINE_EXTRA_ULT, swordsman -> swordsman.getMainHandItem().getItem() instanceof DemoniacVoltageReaverItem && !DemoniacVoltageReaverItem.hasSnakeAnimation(swordsman.getMainHandItem())));
    }

    @Override
    public @Nullable SoundEvent getAttackVoiceSound() {
        return HerobrineVesselsModSounds.ELITE_HEROBRINE_SAY.get();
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
    public void tick() {
        if (!this.level().isClientSide() && !this.snakeStateSanitizedAfterLoad) {
            DemoniacVoltageReaverItem.resetSnakeAnimationAfterEntityLoad(this);
            this.snakeStateSanitizedAfterLoad = true;
        }

        super.tick();
        if (!this.level().isClientSide()) {
            if (this.tickCount % 20 == 0) {
                ItemStack itemStack = this.getMainHandItem();
                if (this.getState() > 0) {
                    if (itemStack.getItem() instanceof DemoniacVoltageReaverItem
                            && itemStack.getTag() != null && !itemStack.getTag().getBoolean("SecondForm")) {
                        itemStack.getTag().putBoolean("SecondForm", true);
                    }
                } else {
                    if (itemStack.getItem() instanceof DemoniacVoltageReaverItem
                            && itemStack.getTag() != null && itemStack.getTag().contains("SecondForm")) {
                        itemStack.getTag().remove("SecondForm");
                    }
                }
            }
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!this.level().isClientSide()) DemoniacVoltageReaverItem.resetSnakeAnimationAfterEntityLoad(this);
        this.snakeStateSanitizedAfterLoad = false;
    }

    public void die(@NotNull DamageSource damagesource) {
        if (RealmProgression.normalRealmDeath(this)) { super.die(damagesource); return; }
        super.die(damagesource);
        if (this.level() instanceof ServerLevel serverLevel) {
            EliteHerobrineKnockedEntity eliteHerobrineKnockedEntity = new EliteHerobrineKnockedEntity(HerobrineVesselsModEntities.ELITE_HEROBRINE_KNOCKED.get(), serverLevel);
            HerobrineInvasion.inherit(this, eliteHerobrineKnockedEntity);

            eliteHerobrineKnockedEntity.moveTo(this.getX(), this.getY(), this.getZ(), serverLevel.getRandom().nextFloat() * 360.0F, 0.0F);
            eliteHerobrineKnockedEntity.getPersistentData().putString("FromElite", "DemoniacVoltageReaver");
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
                .add(Attributes.MAX_HEALTH, 250.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.45D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
        return addEpicFightAttributes(builder);
    }
}
