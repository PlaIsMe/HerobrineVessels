package com.pla.herobrine_vessels.entity;
import com.pla.herobrine_vessels.config.HerobrineVesselsConfig;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataAccessor;
import com.pla.annoyinglib.init.AnnoyingLibModItems;

import com.pla.annoyinglib.config.AnnoyingLibConfig;

import com.pla.annoyinglib.entity.BlockProjectileEntity;

import com.pla.herobrine_vessels.util.LowHerobrineCloneWeapons;

import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;

import com.pla.annoyinglib.clazz.ForceTickEntity;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigStunnableEntity;
import com.pla.herobrine_vessels.util.HerobrineUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages.SpawnEntity;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class EliteHerobrineKnockedEntity extends PathfinderMob implements ForceTickEntity, RigStunnableEntity {
    private int wardenCallingCooldown;
    private boolean initialSpawn = false;
    private boolean wardenCalled;
    private UUID consumingWarden;
    private Vec3 consumptionOrigin;
    private boolean consumptionNoGravity;
    private boolean consumptionEquipmentBroken;
    private static final EntityDataAccessor<Long> CONSUMPTION_START =
            SynchedEntityData.defineId(EliteHerobrineKnockedEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<CompoundTag> CONSUMPTION_ANCHOR =
            SynchedEntityData.defineId(EliteHerobrineKnockedEntity.class, EntityDataSerializers.COMPOUND_TAG);

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CONSUMPTION_START, -1L);
        entityData.define(CONSUMPTION_ANCHOR, new CompoundTag());
    }

    public float consumptionAge(float partial) {
        long start = entityData.get(CONSUMPTION_START);
        return start < 0 ? -1 : Math.max(0, level().getGameTime() - start + partial);
    }

    public void beginConsumption(AvWarden warden, long start) {
        consumingWarden = warden.getUUID();
        consumptionOrigin = position();
        consumptionNoGravity = isNoGravity();
        syncConsumptionAnchor(warden);
        entityData.set(CONSUMPTION_START, start);
        setNoGravity(true);
        setDeltaMovement(Vec3.ZERO);
        RigAnimationController.beginChoreographyPose(this, RigAnimationId.WARDEN_CONSUMED_ELITE, AvWarden.CONSUMPTION_TICKS);
    }

    public void cancelConsumption() {
        if (consumingWarden == null) return;
        consumingWarden = null;
        entityData.set(CONSUMPTION_START, -1L);
        if (consumptionOrigin != null) setPos(consumptionOrigin);
        setNoGravity(consumptionNoGravity);
        RigAnimationController.endChoreographyPose(this);
        RigAnimationController.playHeldPose(this, RigAnimationId.KNOCKED_ELITE);
    }

    private void tickConsumption(ServerLevel level) {
        if (!(level.getEntity(consumingWarden) instanceof AvWarden warden) || !warden.isAlive()) {
            // Allow the paired entity to finish loading before deciding it is gone.
            if (tickCount > 20) cancelConsumption();
            return;
        }
        float age = consumptionAge(0);
        if (!entityData.get(CONSUMPTION_ANCHOR).hasUUID("WardenUuid") || entityData.get(CONSUMPTION_ANCHOR).getInt("WardenId") != warden.getId()) syncConsumptionAnchor(warden);
        if (!consumptionEquipmentBroken && age >= 107) {
            consumptionEquipmentBroken = true;
            boolean broke = false;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.MAINHAND,EquipmentSlot.OFFHAND,EquipmentSlot.HEAD}) {
                ItemStack stack = getItemBySlot(slot);
                if (stack.isEmpty()) continue;
                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM,stack.copy()),getX(),getY()+1.1,getZ(),24,.45,.55,.35,.13);
                setItemSlot(slot,ItemStack.EMPTY);
                broke = true;
            }
            if (broke) level.playSound(null,blockPosition(),SoundEvents.ITEM_BREAK,SoundSource.HOSTILE,1.0F,.75F);
        }
        setPos(consumptionPosition(warden,consumptionOrigin,age));
        setDeltaMovement(Vec3.ZERO);
        setYRot(warden.getYRot()); yBodyRot = getYRot(); setYHeadRot(getYRot());
    }

    private static double smooth(double value) { double t = Mth.clamp(value, 0, 1); return t*t*(3-2*t); }

    private void syncConsumptionAnchor(AvWarden warden) {
        var tag=new CompoundTag();
        tag.putInt("WardenId",warden.getId());tag.putUUID("WardenUuid",warden.getUUID());
        tag.putDouble("X",consumptionOrigin.x);tag.putDouble("Y",consumptionOrigin.y);tag.putDouble("Z",consumptionOrigin.z);
        entityData.set(CONSUMPTION_ANCHOR,tag);
    }

    /** Presentation uses the authoritative path instead of falling several movement packets behind the hands. */
    public Vec3 consumptionRenderPosition(float partial) {
        CompoundTag tag=entityData.get(CONSUMPTION_ANCHOR);
        if (tag.hasUUID("WardenUuid") && level().getEntity(tag.getInt("WardenId")) instanceof AvWarden warden
                && warden.getUUID().equals(tag.getUUID("WardenUuid")) && warden.isConsuming()) {
            return consumptionPosition(warden,new Vec3(tag.getDouble("X"),tag.getDouble("Y"),tag.getDouble("Z")),consumptionAge(partial));
        }
        return getPosition(partial);
    }

    private static Vec3 consumptionPosition(AvWarden warden,Vec3 origin,float age) {
        Vec3 forward=Vec3.directionFromRotation(0,warden.getYRot());
        Vec3 grip=warden.position().add(forward.scale(.78)).add(0,.38,0);
        Vec3 chest=warden.position().add(forward.scale(-.65)).add(0,.45,0);
        return origin.lerp(grip,smooth((age-123)/18D)).lerp(chest,smooth((age-138)/12D));
    }


    public EliteHerobrineKnockedEntity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.ELITE_HEROBRINE_KNOCKED.get(), level);
    }

    public EliteHerobrineKnockedEntity(EntityType<EliteHerobrineKnockedEntity> entitytype, Level level) {
        super(entitytype, level);
        this.wardenCallingCooldown = (int)Math.ceil(HerobrineVesselsConfig.ELITE_KNOCKED_EAT_MINUTES.get() * 1200);
        this.setMaxUpStep(0.6F);
        this.xpReward = 0;
        this.setNoAi(true);
        this.setCustomNameVisible(false);
        this.setPersistenceRequired();
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(HerobrineVesselsModItems.ELITE_OBSIDIAN_LONG.get()));
        this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(HerobrineVesselsModItems.ELITE_OBSIDIAN_BIG.get()));
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(HerobrineVesselsModItems.ELITE_OBSIDIAN_BODY.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("WardenCallingCooldown")) wardenCallingCooldown = pCompound.getInt("WardenCallingCooldown");
        initialSpawn = pCompound.getBoolean("InitialSpawn");
        consumptionEquipmentBroken = pCompound.getBoolean("ConsumptionEquipmentBroken");
        wardenCalled = pCompound.contains("WardenCalled") ? pCompound.getBoolean("WardenCalled") : wardenCallingCooldown < 0;
        if (pCompound.hasUUID("ConsumingWarden")) {
            consumingWarden = pCompound.getUUID("ConsumingWarden");
            entityData.set(CONSUMPTION_START, pCompound.getLong("ConsumptionStart"));
            consumptionOrigin = new Vec3(pCompound.getDouble("ConsumptionX"), pCompound.getDouble("ConsumptionY"), pCompound.getDouble("ConsumptionZ"));
            consumptionNoGravity = pCompound.getBoolean("ConsumptionNoGravity");
        }
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("WardenCallingCooldown", wardenCallingCooldown);
        pCompound.putBoolean("InitialSpawn", this.initialSpawn);
        pCompound.putBoolean("ConsumptionEquipmentBroken", consumptionEquipmentBroken);
        pCompound.putBoolean("WardenCalled", wardenCalled);
        if (consumingWarden != null) {
            pCompound.putUUID("ConsumingWarden", consumingWarden);
            pCompound.putLong("ConsumptionStart", entityData.get(CONSUMPTION_START));
            pCompound.putDouble("ConsumptionX", consumptionOrigin.x); pCompound.putDouble("ConsumptionY", consumptionOrigin.y); pCompound.putDouble("ConsumptionZ", consumptionOrigin.z);
            pCompound.putBoolean("ConsumptionNoGravity", consumptionNoGravity);
        }
    }

    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public @NotNull MobType getMobType() {
        return MobType.UNDEAD;
    }

    public boolean removeWhenFarAway(double d0) {
        return false;
    }

    public double getMyRidingOffset() {
        return -0.35D;
    }

    public SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.fromNamespaceAndPath("minecraft", "entity.generic.hurt"));
    }

    @Override
    public boolean allowsRigStun() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (pSource.getEntity() instanceof AvWarden) return false;
        if (pSource.is(DamageTypes.IN_WALL)) return false;
        return super.hurt(pSource, 1.0F);
    }

    public SoundEvent getDeathSound() {
        return ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.fromNamespaceAndPath("minecraft", "entity.generic.death"));
    }

    private void solidifyFeetAndStandOnTop() {
        if (this.level().isClientSide()) return;

        BlockPos feet = this.getOnPos();
        FluidState fluid = this.level().getFluidState(feet);
        if (fluid.isEmpty()) return;

        this.level().setBlockAndUpdate(feet, Blocks.CRYING_OBSIDIAN.defaultBlockState());

        BlockState bs = this.level().getBlockState(feet);
        VoxelShape shape = bs.getCollisionShape(this.level(), feet, CollisionContext.of(this));
        double top = shape.isEmpty() ? 1.0D : shape.max(Direction.Axis.Y);

        double surfaceY = feet.getY() + top + 1.0E-3;
        double x = this.getX();
        double z = this.getZ();

        this.fallDistance = 0.0F;
        this.setDeltaMovement(this.getDeltaMovement().x, 0.0D, this.getDeltaMovement().z);
        this.setPos(x, surfaceY, z);
        this.setOnGround(true);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos around = feet.offset(dx, 0, dz);
                FluidState fs = this.level().getFluidState(around);
                if (fs.isEmpty()) continue;
                this.level().setBlockAndUpdate(around, Blocks.CRYING_OBSIDIAN.defaultBlockState());
            }
        }
    }

    private void ensureKnockedAnimation() {
        if (!RigAnimationController.hasActiveAnimation(this)) RigAnimationController.playHeldPose(this,RigAnimationId.KNOCKED_ELITE);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            if (!isAlive()) return;
            if (this.tickCount == 1 && !this.initialSpawn) {
                if (AnnoyingLibConfig.TURN_ON_NPC_VOICE.get()) {
                    this.playSound(HerobrineVesselsModSounds.KNOCKED_ELITE_HEROBRINE_SAY_ON_SPAWN.get(), 0.5F, 1.0F);
                }
                this.initialSpawn = true;
            }
            solidifyFeetAndStandOnTop();
            if (this.wardenCallingCooldown >= 0) {
                this.wardenCallingCooldown = this.wardenCallingCooldown - 1;
            }

            if (consumingWarden != null) { tickConsumption((ServerLevel) level()); return; }
            ensureKnockedAnimation();
            if (!wardenCalled && this.wardenCallingCooldown <= 0) {
                ServerLevel level = (ServerLevel) this.level();
                AvWarden warden =
                        new AvWarden(HerobrineVesselsModEntities.AV_WARDEN.get(), level);
                double dist = (this.getBbWidth() + warden.getBbWidth()) * 0.5D + 0.5D;
                Vec3 forward = Vec3.directionFromRotation(0.0F, this.yBodyRot);
                Vec3 spawn = this.position()
                        .subtract(forward.scale(dist))
                        .add(0.0D, 0.001D, 0.0D);

                for (int i = 0; i < 5; i++) {
                    warden.setPos(spawn.x, this.getY(), spawn.z);
                    if (level.noCollision(warden)) break;
                    spawn = spawn.subtract(forward.scale(0.3D));
                }

                // Retry occupied sites without spawning an actor inside terrain.
                if (!level.noCollision(warden)) { wardenCallingCooldown = 20; return; }
                warden.moveTo(spawn.x, this.getY(), spawn.z, this.yBodyRot, 0.0F);
                warden.yBodyRot = this.yBodyRot;
                warden.setYHeadRot(this.yBodyRot);

                warden.finalizeSpawn(level, level.getCurrentDifficultyAt(this.blockPosition()),
                        MobSpawnType.MOB_SUMMONED, null, null);

                if (level.addFreshEntity(warden)) {
                    wardenCalled = true;
                    wardenCallingCooldown = -1;
                    warden.beginConsumption(this);
                }
            }
        }
    }

    public void die(@NotNull DamageSource damageSource) {
        super.die(damageSource);
        if (this.getPersistentData().contains("FromElite")) {
            String fromElite = this.getPersistentData().getString("FromElite");
            HerobrineUtil.dropEliteHerobrineLoot(this.level(), this.getX(), this.getY(), this.getZ(), fromElite);
        }
    }

    private ItemStack randomDamage(ItemStack itemStack) {
        if (!itemStack.isDamageableItem() || itemStack.getMaxDamage() < 3) return itemStack;
        int maxDamage = itemStack.getMaxDamage();
        itemStack.setDamageValue(new Random().nextInt(maxDamage / 3, maxDamage * 3 / 4));
        return itemStack;
    }

    private void equipGearForLowClone(LowShadowHerobrineCloneEntity lowShadowHerobrineCloneEntity, boolean randomWeapon) {
        if (random.nextFloat() < 0.3f) {
            lowShadowHerobrineCloneEntity.setItemSlot(EquipmentSlot.HEAD, randomDamage(new ItemStack(HerobrineVesselsModItems.BROKEN_DIAMOND_HELMET.get())));
        }
        if (random.nextFloat() < 0.3f) {
            lowShadowHerobrineCloneEntity.setItemSlot(EquipmentSlot.CHEST, randomDamage(new ItemStack(HerobrineVesselsModItems.BROKEN_DIAMOND_CHESTPLATE.get())));
        }
        if (random.nextFloat() < 0.3f) {
            lowShadowHerobrineCloneEntity.setItemSlot(EquipmentSlot.LEGS, randomDamage(new ItemStack(HerobrineVesselsModItems.BROKEN_DIAMOND_LEGGINGS.get())));
        }
        if (random.nextFloat() < 0.3f) {
            lowShadowHerobrineCloneEntity.setItemSlot(EquipmentSlot.FEET, randomDamage(new ItemStack(HerobrineVesselsModItems.BROKEN_DIAMOND_BOOTS.get())));
        }
        if (randomWeapon) {
            lowShadowHerobrineCloneEntity.setItemSlot(EquipmentSlot.MAINHAND, randomDamage(new ItemStack(LowHerobrineCloneWeapons.pick(random))));
        }
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor pLevel, @NotNull DifficultyInstance pDifficulty, @NotNull MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData, @Nullable CompoundTag pDataTag) {
        SpawnGroupData spawnGroupData = super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData, pDataTag);
        if (!pLevel.isClientSide()) {
            int d0 = (int) this.getX();
            int d1 = (int) this.getY();
            int d2 = (int) this.getZ();
            RandomSource randomSource = RandomSource.create();

            ServerLevel server = (ServerLevel) this.level();

            final BlockPos feetPos = this.blockPosition();
            final int yFeet = feetPos.getY();
            final int radius = 2;
            final int clearHeight = 3;

            final int totalProjectiles = new Random().nextInt(10, 20);
            for (int i = 0; i < totalProjectiles; i++) {
                double x = this.getX() + Mth.nextDouble(randomSource, -1.5D, 1.5D);
                double y = this.getY() + Mth.nextDouble(randomSource, 1.0D, 1.5D);
                double z = this.getZ() + Mth.nextDouble(randomSource, -1.5D, 1.5D);
                BlockProjectileEntity blockProjectileEntity = new BlockProjectileEntity(pLevel.getLevel(), this, Blocks.CRYING_OBSIDIAN.defaultBlockState());
                blockProjectileEntity.moveTo(new Vec3(x, y, z));
                server.addFreshEntity(blockProjectileEntity);
            }

            server.explode(this, this.getX(), this.getY() + 3, this.getZ(), 3.0F, Level.ExplosionInteraction.MOB);

            for (int dy = 1; dy <= clearHeight; dy++) {
                int y = yFeet + dy;
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        BlockPos pos = new BlockPos(feetPos.getX() + dx, y, feetPos.getZ() + dz);
                        var state = server.getBlockState(pos);
                        if (!state.isAir() && state.getDestroySpeed(server, pos) != -1.0F) {
                            server.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                        }
                    }
                }
            }

            final double forwardDist = Math.max(1.5D, this.getBbWidth() * 1.5D);
            final double sideDist = Math.max(1.2D, this.getBbWidth() * 1.2D);

            final float yaw = this.getYRot();
            final Vec3 forward = Vec3.directionFromRotation(0.0F, yaw).normalize();
            final Vec3 right = new Vec3(-forward.z, 0.0D, forward.x);
            final Vec3 base = this.position().add(forward.scale(forwardDist));

            LowShadowHerobrineCloneEntity lowShadowHerobrineCloneEntityLeft = new LowShadowHerobrineCloneEntity(HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get(), pLevel.getLevel());
            lowShadowHerobrineCloneEntityLeft.moveTo(base.subtract(right.scale(sideDist)));
            equipGearForLowClone(lowShadowHerobrineCloneEntityLeft, true);
            lowShadowHerobrineCloneEntityLeft.setProtectUUID(this.getUUID());
            lowShadowHerobrineCloneEntityLeft.setProtectEntity(this);
            pLevel.getLevel().addFreshEntity(lowShadowHerobrineCloneEntityLeft);

            LowShadowHerobrineCloneEntity lowShadowHerobrineCloneEntityMiddle = new LowShadowHerobrineCloneEntity(HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get(), pLevel.getLevel());
            lowShadowHerobrineCloneEntityMiddle.moveTo(base);
            equipGearForLowClone(lowShadowHerobrineCloneEntityMiddle, false);
            lowShadowHerobrineCloneEntityMiddle.setProtectUUID(this.getUUID());
            lowShadowHerobrineCloneEntityMiddle.setProtectEntity(this);
            lowShadowHerobrineCloneEntityMiddle.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AnnoyingLibModItems.DIAMOND_CLAW.get()));
            lowShadowHerobrineCloneEntityMiddle.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(HerobrineVesselsModItems.ELITE_OBSIDIAN.get()));
            pLevel.getLevel().addFreshEntity(lowShadowHerobrineCloneEntityMiddle);

            LowShadowHerobrineCloneEntity lowShadowHerobrineCloneEntityRight = new LowShadowHerobrineCloneEntity(HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get(), pLevel.getLevel());
            lowShadowHerobrineCloneEntityRight.moveTo(base.add(right.scale(sideDist)));
            equipGearForLowClone(lowShadowHerobrineCloneEntityRight, true);
            lowShadowHerobrineCloneEntityRight.setProtectUUID(this.getUUID());
            lowShadowHerobrineCloneEntityRight.setProtectEntity(this);
            pLevel.getLevel().addFreshEntity(lowShadowHerobrineCloneEntityRight);

            if (this.getPersistentData().contains("FromElite") && this.getPersistentData().getString("FromElite").equals("DemoniacVoltageReaver")) {
                ItemEntity itemEntity = new ItemEntity(this.level(), d0 + Mth.nextDouble(randomSource, -5.0D, 5.0D), d1, d2 + Mth.nextDouble(randomSource, -5.0D, 5.0D), new ItemStack(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER_FRAGMENT.get()));
                itemEntity.setPickUpDelay(10);
                pLevel.addFreshEntity(itemEntity);

                ItemEntity itemEntity1 = new ItemEntity(this.level(), d0 + Mth.nextDouble(randomSource, -5.0D, 5.0D), d1, d2 + Mth.nextDouble(randomSource, -5.0D, 5.0D), new ItemStack(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER_FRAGMENT.get()));
                itemEntity1.setPickUpDelay(10);
                pLevel.addFreshEntity(itemEntity1);

                ItemEntity itemEntity2 = new ItemEntity(this.level(), d0 + Mth.nextDouble(randomSource, -5.0D, 5.0D), d1, d2 + Mth.nextDouble(randomSource, -5.0D, 5.0D), new ItemStack(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER_FRAGMENT.get()));
                itemEntity2.setPickUpDelay(10);
                pLevel.addFreshEntity(itemEntity2);

                ItemEntity itemEntity3 = new ItemEntity(this.level(), d0 + Mth.nextDouble(randomSource, -5.0D, 5.0D), d1, d2 + Mth.nextDouble(randomSource, -5.0D, 5.0D), new ItemStack(HerobrineVesselsModItems.DEMONIAC_VOLTAGE_REAVER_BLADE.get()));
                itemEntity3.setPickUpDelay(10);
                pLevel.addFreshEntity(itemEntity3);
            }

            this.wardenCallingCooldown = (int)Math.ceil(HerobrineVesselsConfig.ELITE_KNOCKED_EAT_MINUTES.get() * 1200);
        }
        return spawnGroupData;
    }

    @Override
    public void baseTick() {
        super.baseTick();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(@NotNull Entity other) {
    }

    @Override
    public void push(@NotNull Entity other) {
    }

    @Override
    public void knockback(double strength, double x, double z) {
    }

    public static Builder createAttributes() {
        Builder builder = Mob.createMobAttributes();

        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.06D);
        builder = builder.add(Attributes.MAX_HEALTH, 20.0D);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 1.0D);
        builder = builder.add(Attributes.FOLLOW_RANGE, 24.0D);
        builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
        return builder;
    }
}
