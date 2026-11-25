package com.pla.herobrine_vessels.entity;

import com.pla.annoyinglib.init.AnnoyingLibModParticleTypes;
import com.pla.annoyinglib.init.AnnoyingLibModSounds;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModParticleTypes;

import com.pla.annoyinglib.init.*;
import com.pla.herobrine_vessels.item.EnderSlayerScytheItem;
import com.pla.annoyinglib.task.DelayedTask;
import com.pla.annoyinglib.util.ScreenShakeUtil;
import com.pla.annoyinglib.util.WeaponEnchantmentDamageUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.HitResult;
import com.pla.herobrine_vessels.world.VesselsRealm;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages.SpawnEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Random;
import java.util.UUID;

public class DragonMeteoriteEntity extends PathfinderMob {
    private Vec3 posToAim;
    private HerobrineDragonEntity owner;
    private UUID capeCaster;

    private boolean motionInited = false;
    private double xd = 0.0;
    private double yd = 0.0;
    private double zd = 0.0;

    public void setPosToAim(@Nullable Vec3 pos) {
        this.posToAim = pos;
        this.motionInited = false;
    }

    public void launchFromCape(Player player) {
        capeCaster = player.getUUID();
        Vec3 direction = player.getLookAngle();
        moveTo(player.getX(), player.getEyeY() - getBbHeight() * .5, player.getZ(), player.getYRot(), player.getXRot());
        setPosToAim(position().add(direction.scale(48)));
        setDeltaMovement(direction.scale(1.8));
        setNoGravity(true);
        setInvulnerable(true);
    }

    public HerobrineDragonEntity getOwner() {
        return owner;
    }

    public void setOwner(HerobrineDragonEntity owner) {
        this.owner = owner;
    }

    private float getExplosionDamage() {
        LivingEntity summoner = this.owner != null ? this.owner.getSummoner() : null;
        return WeaponEnchantmentDamageUtil.addSharpnessBonus(12.0F, summoner, EnderSlayerScytheItem.class);
    }

    public DragonMeteoriteEntity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.DRAGON_METEORITE.get(), level);
    }

    public DragonMeteoriteEntity(EntityType<DragonMeteoriteEntity> entitytype, Level level) {
        super(entitytype, level);
        this.setMaxUpStep(0.6F);
        this.xpReward = 0;
        this.setNoAi(false);
        this.setPersistenceRequired();
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (capeCaster != null) tag.putUUID("CapeCaster", capeCaster);
        if (posToAim != null) {
            tag.putDouble("AimX", posToAim.x);
            tag.putDouble("AimY", posToAim.y);
            tag.putDouble("AimZ", posToAim.z);
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        capeCaster = tag.hasUUID("CapeCaster") ? tag.getUUID("CapeCaster") : null;
        if (tag.contains("AimX") && tag.contains("AimY") && tag.contains("AimZ")) {
            this.posToAim = new Vec3(tag.getDouble("AimX"), tag.getDouble("AimY"), tag.getDouble("AimZ"));
        } else {
            this.posToAim = null;
        }
        this.motionInited = false;
    }

    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    protected void registerGoals() {
        super.registerGoals();
    }

    public @NotNull MobType getMobType() {
        return MobType.UNDEFINED;
    }

    public boolean removeWhenFarAway(double d0) {
        return false;
    }

    public boolean hurt(DamageSource damagesource, float f) {
        return !damagesource.is(DamageTypes.IN_FIRE)
                && (!(damagesource.getDirectEntity() instanceof AbstractArrow)
                && (!(damagesource.getDirectEntity() instanceof Player)
                && (!(damagesource.getDirectEntity() instanceof ThrownPotion)
                && !(damagesource.getDirectEntity() instanceof AreaEffectCloud)
                && (!damagesource.is(DamageTypes.FALL)
                && (!damagesource.is(DamageTypes.CACTUS)
                && (!damagesource.is(DamageTypes.DROWN)
                && (!damagesource.is(DamageTypes.LIGHTNING_BOLT)
                && (!damagesource.is(DamageTypes.EXPLOSION)
                && !damagesource.is(DamageTypes.PLAYER_EXPLOSION)
                && (!damagesource.is(DamageTypes.TRIDENT)
                && (!damagesource.is(DamageTypes.FALLING_ANVIL)
                && (!damagesource.is(DamageTypes.DRAGON_BREATH)
                && (!damagesource.is(DamageTypes.WITHER)
                && !damagesource.is(DamageTypes.WITHER_SKULL)
                && super.hurt(damagesource, f)))))))))))));
    }

    public boolean ignoreExplosion() {
        return true;
    }

    public boolean fireImmune() {
        return true;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor pLevel, @NotNull DifficultyInstance pDifficulty, @NotNull MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData, @Nullable CompoundTag pDataTag) {
        this.setInvulnerable(true);
        this.playSound(AnnoyingLibModSounds.MUFFLED_BOOM.get(), new Random().nextFloat(34.0F, 42.0F), new Random().nextFloat(0.0F, 0.2F));
        return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData, pDataTag);
    }

    @Override
    public void tick() {
        Vec3 previousPosition = position();
        super.tick();
        if (level().isClientSide && isAlive()) emitTrail(previousPosition);
    }

    private void emitTrail(Vec3 previousPosition) {
        Vec3 movement = position().subtract(previousPosition);
        double distance = movement.length();
        if (distance < .02 && tickCount > 1) return;

        // Fill gaps between flight samples, but cap the streak during a large network correction.
        double trailLength = Math.min(distance, 2.4);
        int samples = Math.max(1, Mth.ceil(trailLength));
        Vec3 step = movement.normalize().scale(trailLength / samples);
        Vec3 sample = position().add(0, getBbHeight() * .5, 0).subtract(step.scale(.5));
        for (int i = 0; i < samples; i++) {
            level().addParticle(HerobrineVesselsModParticleTypes.METEORITE_TRAIL.get(), true,
                    sample.x, sample.y, sample.z, 0, .01, 0);
            sample = sample.subtract(step);
        }
    }

    public void baseTick() {
        super.baseTick();
        if (this.level() instanceof ServerLevel serverLevel) {
            double d0 = this.getX();
            double d1 = this.getY();
            double d2 = this.getZ();

            double d3;
            double d4;
            double d5;

            this.setInvulnerable(true);
            if (!motionInited) {
                if (posToAim != null) {
                    Vec3 from = this.position();
                    Vec3 dir = posToAim.subtract(from);

                    double dist = dir.length();
                    if (dist > 1.0E-4) {
                        // tá»‘c Ä‘á»™ tá»•ng â€“ chá»‰nh tuá»³ Ã½
                        double speed = 1.8D;

                        Vec3 vel = dir.scale(speed / dist);
                        xd = vel.x;
                        yd = vel.y;
                        zd = vel.z;
                    } else {
                        xd = yd = zd = 0.0D;
                    }
                } else {
                    RandomSource r = serverLevel.getRandom();
                    xd = Mth.nextDouble(r, -0.7D, 0.7D);
                    yd = -1.8D;
                    zd = Mth.nextDouble(r, -0.7D, 0.7D);
                }
                motionInited = true;
            }

            boolean capeImpact = false;
            if (capeCaster != null) {
                Vec3 movement = new Vec3(xd, yd, zd);
                Vec3 from = position().add(0, getBbHeight() * .5, 0);
                Vec3 to = from.add(movement);
                if (tickCount > 40 || !serverLevel.hasChunkAt(BlockPos.containing(to))) { discard(); return; }
                var wall = serverLevel.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                Vec3 end = wall.getLocation();
                var hit = ProjectileUtil.getEntityHitResult(serverLevel, this, from, end,
                        getBoundingBox().expandTowards(movement).inflate(.25),
                        entity -> entity instanceof LivingEntity living && living.isAlive()
                                && !entity.getUUID().equals(capeCaster) && !entity.isSpectator()
                                && !(entity instanceof DragonMeteoriteEntity));
                capeImpact = hit != null || wall.getType() == HitResult.Type.BLOCK;
                if (capeImpact) {
                    Vec3 impact = hit != null ? hit.getLocation() : end.subtract(movement.normalize().scale(.02));
                    d0 = impact.x;
                    d1 = impact.y;
                    d2 = impact.z;
                }
            }
            if (capeImpact || onGround() || isInWall() || posToAim != null && position().distanceToSqr(posToAim) < 1.0D) {
                LivingEntity summoner = capeCaster != null && serverLevel.getEntity(capeCaster) instanceof LivingEntity caster
                        ? caster : owner == null ? null : owner.getSummoner();
                boolean alterTerrain = capeCaster == null || serverLevel.dimension() != VesselsRealm.KEY
                        && serverLevel.getBlockState(BlockPos.containing(d0, d1, d2)).canBeReplaced();
                serverLevel.explode(capeCaster == null ? null : summoner, d0, d1, d2,
                        new Random().nextFloat(2.0F, 4.0F), alterTerrain ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
                ScreenShakeUtil.applyScreenShake(serverLevel, this.position(), 24.0, 20, 6);

                RandomSource randomSource = serverLevel.getRandom();
                BlockState endfireState = HerobrineVesselsModBlocks.END_FIRE.get().defaultBlockState();

                for (int i = 0; alterTerrain && i < 25; i++) {
                    BlockPos pos = BlockPos.containing(d0, d1, d2);
                    serverLevel.setBlock(pos, endfireState, 3);
                    FallingBlockEntity fallingBlockEntity = FallingBlockEntity.fall(serverLevel, pos, endfireState);
                    fallingBlockEntity.time = 1;
                    fallingBlockEntity.dropItem = false;

                    double vx = Mth.nextDouble(randomSource, -0.15D, 0.15D);
                    double vy = Mth.nextDouble(randomSource,  0.2D, 0.5D);
                    double vz = Mth.nextDouble(randomSource, -0.15D, 0.15D);

                    fallingBlockEntity.setDeltaMovement(vx, vy, vz);
                    fallingBlockEntity.hasImpulse = true;
                }

                if (alterTerrain) FallingBlockEntity.fall(serverLevel, BlockPos.containing(d0, d1, d2), Blocks.CRYING_OBSIDIAN.defaultBlockState());
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, d0, d1, d2, 1, 0.0D, 0.0D, 0.0D, 0.0D);

                Vec3 center = new Vec3(d0, d1, d2);
                AABB box = new AABB(center, center).inflate(10.0D);

                var damageTypeReg = serverLevel.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
                DamageSource damageSource = new DamageSource(damageTypeReg.getHolderOrThrow(DamageTypes.EXPLOSION), this);
                float damage = this.getExplosionDamage();

                for (LivingEntity entity : serverLevel.getEntitiesOfClass(LivingEntity.class, box,
                        livingEntity -> livingEntity.isAlive()
                                && !(livingEntity instanceof DragonMeteoriteEntity)
                                && !(livingEntity instanceof HerobrineDragonEntity)
                                && livingEntity != summoner)) {

                    Vec3 dir = entity.position().subtract(center);
                    double dist = Math.max(0.001D, dir.length());
                    double falloff = 1.0D - Math.min(dist / 10.0D, 1.0D);

                    Vec3 push = dir.scale(1.0D / dist)
                            .scale(1.2D * falloff)
                            .add(0.0D, 0.35D * falloff, 0.0D);

                    entity.setDeltaMovement(entity.getDeltaMovement().add(push));
                    if (summoner != null) {
                        entity.hurt(damageSources().indirectMagic(this, summoner), damage);
                    } else {
                        entity.hurt(damageSource, damage);
                    }
                    entity.hasImpulse = true;
                }

                this.playSound(SoundEvents.GENERIC_EXPLODE, 5.0F, 0.0F);
                this.playSound(SoundEvents.FIREWORK_ROCKET_TWINKLE_FAR, 6.0F, 0.0F);
                this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 10.0F, 0.0F);
                this.discard();
                return;
            }

            this.setNoGravity(true);
            this.setDeltaMovement(xd, yd, zd);
            this.hasImpulse = true;

            if (posToAim != null) {
                Vec3 fromEye = this.getEyePosition();
                Vec3 toEye = posToAim;

                double dx = toEye.x - fromEye.x;
                double dz = toEye.z - fromEye.z;
                double dy = toEye.y - fromEye.y;
                double distXZ = Math.sqrt(dx * dx + dz * dz);

                float yaw = (float)(Mth.atan2(dz, dx) * (180F / Math.PI)) - 90F;
                float pitch = (float)(-(Mth.atan2(dy, distXZ) * (180F / Math.PI)));

                this.setYRot(yaw);
                this.setYHeadRot(yaw);
                this.setYBodyRot(yaw);
                this.setXRot(pitch);
            }

            if (capeCaster != null) return;
            d3 = -5.0D;
            for (int i = 0; i < 10; ++i) {
                d4 = -5.0D;

                for (int j = 0; j < 10; ++j) {
                    d5 = -5.0D;

                    for (int k = 0; k < 10; ++k) {
                        if ((double) serverLevel.getBlockState(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5)).getDestroySpeed(serverLevel, BlockPos.containing(d0 + d3, d1 + d4, d2 + d5)) < 0.4D && serverLevel.getBlockState(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5)).getDestroySpeed(serverLevel, BlockPos.containing(d0 + d3, d1 + d4, d2 + d5)) >= 0.0F) {
                            serverLevel.destroyBlock(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5), false);
                            serverLevel.updateNeighborsAt(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5), serverLevel.getBlockState(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5)).getBlock());
                            serverLevel.scheduleTick(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5), serverLevel.getBlockState(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5)).getBlock(), 1);
                        }

                        if (serverLevel.getBlockState(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5)).is(BlockTags.create(ResourceLocation.fromNamespaceAndPath("minecraft", "logs")))) {
                            serverLevel.destroyBlock(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5), false);
                            serverLevel.updateNeighborsAt(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5), serverLevel.getBlockState(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5)).getBlock());
                            serverLevel.scheduleTick(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5), serverLevel.getBlockState(BlockPos.containing(d0 + d3, d1 + d4, d2 + d5)).getBlock(), 1);
                        }
                        ++d5;
                    }
                    ++d4;
                }
                ++d3;
            }

            if (this.isInWaterOrBubble()) {
                for (int i = 0; i < 10; ++i) {
                    serverLevel.addParticle(AnnoyingLibModParticleTypes.BIG_SPLASH.get(), d0 + Mth.nextDouble(RandomSource.create(), -1.0D, 1.0D), d1 + 2.0D, d2 + Mth.nextDouble(RandomSource.create(), -1.0D, 1.0D), 0.0D, 1.0D, 0.0D);
                }
            }

            if (!this.isInWaterOrBubble()) {
                Entity entity = this;
                BlockPos splash = blockPosition();
                new DelayedTask(2) {
                    @Override
                    public void run() {
                        if (entity.isInWaterOrBubble()) {
                            serverLevel.playSound(null, splash, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.NEUTRAL, 6.0F, 0.0F);
                        }
                    }
                };
            }

            serverLevel.sendParticles(ParticleTypes.EXPLOSION, d0, d1 + 0.5D, d2, 0, 0.0D, 1.0D, 0.0D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.FLASH, d0, d1 + 0.5D, d2, 0, 0.0D, 1.0D, 0.0D, 0.0D);

            for (int i = 0; i < 20; ++i) {
                serverLevel.sendParticles(
                        ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        d0 + Mth.nextDouble(RandomSource.create(), -2.0D, 2.0D),
                        d1 + Mth.nextDouble(RandomSource.create(), -1.5D, 2.5D),
                        d2 + Mth.nextDouble(RandomSource.create(), -2.0D, 2.0D),
                        0, 0.0D, 0.01D, 0.0D, 0.0D);
            }
        }
    }

    public static void init() {}

    public static Builder createAttributes() {
        Builder builder = Mob.createMobAttributes();

        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3D);
        builder = builder.add(Attributes.MAX_HEALTH, 10.0D);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 3.0D);
        builder = builder.add(Attributes.FOLLOW_RANGE, 200.0D);
        return builder;
    }
}
