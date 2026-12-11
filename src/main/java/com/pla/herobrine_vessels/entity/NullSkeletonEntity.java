package com.pla.herobrine_vessels.entity;

import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.util.HerobrinePortalUtil;

import com.pla.annoyinglib.util.TeamUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.UUID;

public class NullSkeletonEntity extends AbstractSkeleton {
    private static final double TELEPORT_DISTANCE_SQUARED = 600.0D;
    private static final double BASE_HEALTH = 36.0D;
    private static final double BASE_ARMOR = 4.0D;

    protected UUID nullUUID;
    protected NullEntity nullEntity;
    private long nextNullTeleportCheck;

    protected UUID playerUUID;
    protected Player player;

    public boolean isSummoning() {
        return isAlive() && getPersistentData().getBoolean(HerobrinePortalUtil.NBT_RISING);
    }

    public NullSkeletonEntity(PlayMessages.SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.NULL_SKELETON.get(), level);
    }

    public void setPlayer(Player player) {
        this.playerUUID = player.getUUID();
        this.player = player;
    }

    public NullEntity getNullEntity() {
        return nullEntity;
    }

    public void setNullEntity(NullEntity nullEntity) {
        this.nullUUID = nullEntity.getUUID();
        this.nullEntity = nullEntity;
    }

    public NullSkeletonEntity(EntityType<NullSkeletonEntity> entitytype, Level level) {
        super(entitytype, level);
        this.setMaxUpStep(2.0F);
        this.xpReward = 2;
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);
        this.setDropChance(EquipmentSlot.LEGS, 0.0F);
        this.setDropChance(EquipmentSlot.FEET, 0.0F);
    }

    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    private boolean isOwner(LivingEntity livingEntity) {
        return livingEntity instanceof Player playerEntity && playerUUID != null && playerUUID.equals(playerEntity.getUUID());
    }

    private boolean validTarget(LivingEntity livingEntity) {
        return livingEntity != null && livingEntity.isAlive() && !isOwner(livingEntity);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(1, new Goal() {
            @Override
            public boolean canUse() {
                return nullEntity != null && nullEntity.isAlive()
                        && horizontalDistanceToNullSqr() > 18.0D * 18.0D;
            }

            @Override
            public void tick() {
                if (nullEntity != null && nullEntity.isAlive()) {
                    getNavigation().moveTo(nullEntity, 2.0D);
                    getLookControl().setLookAt(nullEntity, 30.0F, 30.0F);
                    if (horizontalDistanceToNullSqr() > 20.0D) {
                        if (getNavigation().isDone()) {
                            getNavigation().moveTo(nullEntity, 2.0D);
                        }
                    } else {
                        getNavigation().stop();
                    }
                }
            }

            @Override
            public boolean canContinueToUse() {
                return nullEntity != null && nullEntity.isAlive()
                        && horizontalDistanceToNullSqr() > 50.0D * 50.0D;
            }
        });
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                livingEntity -> validTarget(livingEntity)
                        && player != null && player.isAlive()
                        && player.getLastHurtByMob() == livingEntity
        ));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                livingEntity -> validTarget(livingEntity)
                        && player != null && player.isAlive()
                        && player.getLastHurtMob() == livingEntity
        ));

        this.goalSelector.addGoal(1, new Goal() {
            @Override
            public boolean canUse() {
                return player != null && player.isAlive() && distanceTo(player) > (float)20.0D * 0.9F;
            }

            @Override
            public void tick() {
                if (player != null && player.isAlive()) {
                    getNavigation().moveTo(player, 2.0D);
                    getLookControl().setLookAt(player, 30.0F, 30.0F);
                    if (distanceToSqr(player) > 20.0D) {
                        if (getNavigation().isDone()) {
                            getNavigation().moveTo(player, 2.0D);
                        }
                    } else {
                        getNavigation().stop();
                    }
                }
            }

            @Override
            public boolean canContinueToUse() {
                return player != null && player.isAlive() && distanceTo(player) > 50.0D;
            }
        });
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                livingEntity -> validTarget(livingEntity)
                        && nullEntity != null && nullEntity.isAlive()
                        && nullEntity.getTarget() == livingEntity
        ));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                livingEntity -> validTarget(livingEntity)
                        && nullEntity != null && nullEntity.isAlive()
                        && nullEntity.getLastHurtByMob() == livingEntity
        ));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                livingEntity -> validTarget(livingEntity)
                        && nullEntity != null && nullEntity.isAlive()
                        && nullEntity.getLastHurtMob() == livingEntity
        ));
    }

    public @NotNull MobType getMobType() {
        return MobType.UNDEAD;
    }

    public double getMyRidingOffset() {
        return -0.35D;
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }

    protected @NotNull SoundEvent getHurtSound(@NotNull DamageSource pDamageSource) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    protected @NotNull SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }

    protected @NotNull SoundEvent getStepSound() {
        return SoundEvents.WITHER_SKELETON_STEP;
    }

    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor serverLevelAccessor, @NotNull DifficultyInstance difficultyInstance, @NotNull MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawngroupdata, @Nullable CompoundTag compoundtag) {
        if (this.nullEntity != null) {
            TeamUtil.addOrJoinTeam(this, "herobrine");
        }
        this.setCanPickUpLoot(true);
        return super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawngroupdata, compoundtag);
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity pEntity) {
        if (pEntity instanceof Player hurtPlayer && this.playerUUID != null && this.playerUUID.equals(hurtPlayer.getUUID())) {
            return false;
        }
        if (pEntity instanceof NullEntity hurtNull && this.nullUUID != null && this.nullUUID.equals(hurtNull.getUUID())) {
            return false;
        }

        if (this.player != null) {
            float f = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float f1 = (float)this.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
            if (pEntity instanceof LivingEntity) {
                f += EnchantmentHelper.getDamageBonus(this.getMainHandItem(), ((LivingEntity)pEntity).getMobType());
                f1 += (float)EnchantmentHelper.getKnockbackBonus(this);
            }

            int i = EnchantmentHelper.getFireAspect(this);
            if (i > 0) {
                pEntity.setSecondsOnFire(i * 4);
            }

            boolean flag = pEntity.hurt(this.damageSources().playerAttack(this.player), f);
            if (flag) {
                if (f1 > 0.0F && pEntity instanceof LivingEntity) {
                    ((LivingEntity)pEntity).knockback(f1 * 0.5F, Mth.sin(this.getYRot() * ((float)Math.PI / 180F)), -Mth.cos(this.getYRot() * ((float)Math.PI / 180F)));
                    this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0F, 0.6));
                }
                this.doEnchantDamageEffects(this, pEntity);
                this.setLastHurtMob(pEntity);
            }

            return flag;
        } else {
            return super.doHurtTarget(pEntity);
        }
    }

    @Override
    public void tick() {
        if (!level().isClientSide && isSummoning()) noPhysics = true;
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel) {
            if (this.tickCount == 1) {
                ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
                sword.enchant(Enchantments.FIRE_ASPECT, 1);
                sword.enchant(Enchantments.UNBREAKING, 1);
                sword.enchant(Enchantments.KNOCKBACK, 1);
                sword.enchant(Enchantments.SHARPNESS, 1);
                this.setItemSlot(EquipmentSlot.MAINHAND, sword);
                ItemStack helmet = new ItemStack(Items.DIAMOND_HELMET);
                helmet.enchant(Enchantments.THORNS, 1);
                helmet.enchant(Enchantments.UNBREAKING, 1);
                helmet.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 1);
                this.setItemSlot(EquipmentSlot.HEAD, helmet);
            }
            if (nullEntity == null && nullUUID != null) {
                Entity entity = serverLevel.getEntity(nullUUID);
                if (entity instanceof NullEntity entityNull) {
                    nullEntity = entityNull;
                } else {
                    nullEntity = null;
                }
            }
            if (nullEntity != null && !nullEntity.isAlive()) {
                nullEntity = null;
                nullUUID = null;
                this.kill();
            }
            if (this.isAlive() && !isSummoning() && nullEntity != null && nullEntity.level() == serverLevel
                    && this.distanceToSqr(nullEntity) > TELEPORT_DISTANCE_SQUARED
                    && serverLevel.getGameTime() >= nextNullTeleportCheck) {
                nextNullTeleportCheck = serverLevel.getGameTime() + 10;
                teleportToGroundNearNull(serverLevel);
            }

            if (player == null && playerUUID != null) {
                player = serverLevel.getPlayerByUUID(playerUUID);
            }
            if (player != null && !player.isAlive()) {
                player = null;
                playerUUID = null;
                this.kill();
            }
            if (player != null && player.isAlive()) {
                double distanceSq = this.distanceToSqr(player);

                if (distanceSq > 600.0D) {
                    this.teleportTo(
                            player.getX(),
                            player.getY(),
                            player.getZ()
                    );
                }
            }
        }
    }

    private double horizontalDistanceToNullSqr() {
        return nullEntity.position().subtract(this.position()).horizontalDistanceSqr();
    }

    private void teleportToGroundNearNull(ServerLevel level) {
        BlockPos ownerPos = nullEntity.blockPosition();
        for (BlockPos column : BlockPos.spiralAround(ownerPos, 2, Direction.EAST, Direction.SOUTH)) {
            if (!level.hasChunkAt(column)) continue;
            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ());
            int startY = Math.min(Math.min(ownerPos.getY(), surfaceY), level.getMaxBuildHeight() - 2);
            BlockPos.MutableBlockPos feet = new BlockPos.MutableBlockPos(column.getX(), startY, column.getZ());
            for (; feet.getY() > level.getMinBuildHeight(); feet.move(Direction.DOWN)) {
                BlockPos floor = feet.below();
                if (!level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) continue;
                Vec3 landing = Vec3.atBottomCenterOf(feet);
                AABB box = this.getDimensions(this.getPose()).makeBoundingBox(landing);
                if (!level.getWorldBorder().isWithinBounds(box) || !level.noCollision(this, box)
                        || level.containsAnyLiquid(box)) break;

                if (this.distanceToSqr(landing) > TELEPORT_DISTANCE_SQUARED) {
                    this.getNavigation().stop();
                    this.teleportTo(landing.x, landing.y, landing.z);
                    this.setDeltaMovement(Vec3.ZERO);
                    this.resetFallDistance();
                }
                return;
            }
        }
    }

    public boolean isOwnedBy(Player owner) {
        return owner != null && playerUUID != null && playerUUID.equals(owner.getUUID());
    }

    @Override
    public boolean hurt(@NotNull DamageSource pSource, float pAmount) {
        if (isSummoning() && !pSource.is(DamageTypes.GENERIC_KILL)) return false;
        if (player != null && pSource.getEntity() == player) return false;
        if (nullEntity != null && pSource.getEntity() == nullEntity) return false;
        return super.hurt(pSource, pAmount);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("UpdatedSkeletonDefense", true);
        if (nullUUID != null) {
            tag.putUUID("NullUUID", nullUUID);
        }
        if (playerUUID != null) {
            tag.putUUID("PlayerUUID", playerUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!tag.getBoolean("UpdatedSkeletonDefense")) {
            var health = this.getAttribute(Attributes.MAX_HEALTH);
            if (health != null && health.getBaseValue() == 30.0D) health.setBaseValue(BASE_HEALTH);
            var armor = this.getAttribute(Attributes.ARMOR);
            if (armor != null && armor.getBaseValue() == 0.0D) armor.setBaseValue(BASE_ARMOR);
        }
        if (tag.hasUUID("NullUUID")) {
            nullUUID = tag.getUUID("NullUUID");
        }
        if (tag.hasUUID("PlayerUUID")) {
            playerUUID = tag.getUUID("PlayerUUID");
        }
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        AttributeSupplier.Builder builder = Mob.createMobAttributes();

        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.35D);
        builder = builder.add(Attributes.MAX_HEALTH, BASE_HEALTH);
        builder = builder.add(Attributes.ARMOR, BASE_ARMOR);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 0.0D);
        builder = builder.add(Attributes.FOLLOW_RANGE, 24.0D);
        return builder;
    }
}
