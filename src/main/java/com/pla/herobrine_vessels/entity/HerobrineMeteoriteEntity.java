package com.pla.herobrine_vessels.entity;

import com.pla.herobrine_vessels.util.GodAbilities;

import com.pla.annoyinglib.init.AnnoyingLibModParticleTypes;
import com.pla.annoyinglib.init.AnnoyingLibModSounds;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModParticleTypes;

import com.pla.annoyinglib.util.ScreenShakeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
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
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages.SpawnEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Random;
import java.util.UUID;

public class HerobrineMeteoriteEntity extends PathfinderMob {
    private static final int TRAIL_INTERVAL = 2;
    private static final int FLIGHT_PARTICLE_INTERVAL = 4;

    private Vec3 posToAim;
    private UUID capeCaster;
    private Vec3 lastTrailPosition;
    private boolean wasWet;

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

    public HerobrineMeteoriteEntity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.HEROBRINE_METEORITE.get(), level);
    }

    public HerobrineMeteoriteEntity(EntityType<HerobrineMeteoriteEntity> entitytype, Level level) {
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
        super.tick();
        if (level().isClientSide && isAlive()
                && (lastTrailPosition == null || (tickCount + getId()) % TRAIL_INTERVAL == 0)) {
            Vec3 current = position();
            emitTrail(lastTrailPosition == null ? current : lastTrailPosition, current);
            lastTrailPosition = current;
        }
    }

    private void emitTrail(Vec3 previousPosition, Vec3 current) {
        Vec3 movement = current.subtract(previousPosition);
        double distance = movement.length();
        if (distance < .02 && tickCount > 1) return;

        // Fill gaps between flight samples, but cap the streak during a large network correction.
        double trailLength = Math.min(distance, 3.6);
        int samples = trailLength > 1.8 ? 2 : 1;
        Vec3 step = movement.normalize().scale(trailLength / samples);
        Vec3 sample = current.add(0, getBbHeight() * .5, 0).subtract(step.scale(.5));
        for (int i = 0; i < samples; i++) {
            level().addParticle(HerobrineVesselsModParticleTypes.METEORITE_TRAIL.get(),
                    sample.x, sample.y, sample.z, 0, .01, 0);
            sample = sample.subtract(step);
        }
    }

    public void baseTick() {
        super.baseTick();
        if (this.level() instanceof ServerLevel serverLevel) {
            if (GodAbilities.castEffectExpired(this)) { discard(); return; }
            double d0 = this.getX();
            double d1 = this.getY();
            double d2 = this.getZ();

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
                                && !(entity instanceof HerobrineMeteoriteEntity));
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
                        ? caster : null;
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
                float damage = 12.0F;

                for (LivingEntity entity : serverLevel.getEntitiesOfClass(LivingEntity.class, box,
                        livingEntity -> livingEntity.isAlive()
                                && !(livingEntity instanceof HerobrineMeteoriteEntity)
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
            clearFlightPath(serverLevel, blockPosition());
            emitFlightParticles(serverLevel);
        }
    }

    private static void clearFlightPath(ServerLevel level, BlockPos center) {
        int minX = center.getX() - 5, maxX = center.getX() + 4;
        int minZ = center.getZ() - 5, maxZ = center.getZ() + 4;
        int minY = Math.max(level.getMinBuildHeight(), center.getY() - 5);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, center.getY() + 4);
        if (minY > maxY) return;

        // Visit loaded sections only. A meteorite in open sky usually has no blocks to inspect.
        for (int cx = minX >> 4; cx <= (maxX >> 4); cx++) {
            for (int cz = minZ >> 4; cz <= (maxZ >> 4); cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (int sy = minY >> 4; sy <= (maxY >> 4); sy++) {
                    LevelChunkSection section = chunk.getSection(chunk.getSectionIndex(sy << 4));
                    if (section.hasOnlyAir()) continue;
                    for (BlockPos cursor : BlockPos.betweenClosed(
                            Math.max(minX, cx << 4), Math.max(minY, sy << 4), Math.max(minZ, cz << 4),
                            Math.min(maxX, (cx << 4) + 15), Math.min(maxY, (sy << 4) + 15), Math.min(maxZ, (cz << 4) + 15))) {
                        BlockState state = section.getBlockState(cursor.getX() & 15, cursor.getY() & 15, cursor.getZ() & 15);
                        if (state.isAir()) continue;
                        float hardness = state.getDestroySpeed(level, cursor);
                        if (state.is(BlockTags.LOGS) || (hardness >= 0.0F && hardness < 0.4F)) {
                            BlockPos pos = cursor.immutable();
                            if (level.destroyBlock(pos, false)) {
                                BlockState replacement = level.getBlockState(pos);
                                if (!replacement.isAir()) level.scheduleTick(pos, replacement.getBlock(), 1);
                            }
                        }
                    }
                }
            }
        }
    }

    private void emitFlightParticles(ServerLevel level) {
        boolean wet = isInWaterOrBubble();
        if (wet && !wasWet) {
            level.playSound(null, blockPosition(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.NEUTRAL, 6.0F, 0.0F);
        }
        wasWet = wet;

        // Offset the cadence across meteorites so a shower does not send every burst together.
        if ((tickCount + getId()) % FLIGHT_PARTICLE_INTERVAL != 0) return;
        double x = getX(), y = getY(), z = getZ();
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.5, z, 4, 1.15, 1.15, 1.15, 0.01);
        level.sendParticles(ParticleTypes.EXPLOSION, x, y + 0.5, z, 0, 0, 1, 0, 0);
        level.sendParticles(ParticleTypes.FLASH, x, y + 0.5, z, 0, 0, 1, 0, 0);
        if (wet) {
            level.sendParticles(AnnoyingLibModParticleTypes.BIG_SPLASH.get(), x, y + 2, z, 4, 0.6, 0, 0.6, 0.05);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        var tag = getPersistentData();
        if (tag.hasUUID(GodAbilities.METEOR_OWNER)) {
            GodAbilities.finishCastEffect(this, tag.getUUID(GodAbilities.METEOR_OWNER), reason);
        }
        super.remove(reason);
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
