package com.pla.herobrine_vessels.util;
import com.pla.herobrine_vessels.world.RealmProgression;

import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.annoyinglib.rig.RigColliderAnchor;
import com.pla.annoyinglib.rig.pose.RigPoseSampler;
import com.pla.annoyinglib.task.DelayedTask;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.clazz.NullWeapon;
import com.pla.herobrine_vessels.entity.BlackHoleEntity;
import com.pla.herobrine_vessels.entity.VesselSpikeEntity;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import com.pla.herobrine_vessels.entity.GodHandObsidianEntity;
import com.pla.herobrine_vessels.entity.VesselColossusEntity;
import com.pla.herobrine_vessels.entity.PortalEntity;
import com.pla.herobrine_vessels.item.TransporterFragmentItem;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.network.ClientboundHerobrinePortalFx;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;

/** God-only orchestration. Existing obsidian blocks and projectiles retain their own lifecycle. */
public final class GodAbilities {
    public static final String CAST_EFFECT_EXPIRY = "GodCastEffectExpiry";
    public static final String METEOR_OWNER = "GodMeteorOwner";

    private GodAbilities() {}

    public static void handObsidian(ServerLevel level, HerobrineEntity god, LivingEntity primary, int mode, int duration) {
        LivingEntity secondary = level.getEntitiesOfClass(LivingEntity.class, god.getBoundingBox().inflate(32),
                e -> e != primary && god.validVictim(e)).stream().min(java.util.Comparator.comparingDouble(god::distanceToSqr)).orElse(primary);
        for (boolean left : new boolean[]{true, false}) {
            GodHandObsidianEntity hand = HerobrineVesselsModEntities.GOD_HAND_OBSIDIAN.get().create(level);
            if (hand == null) continue;
            hand.begin(god, left ? primary : secondary, left, mode, duration); level.addFreshEntity(hand);
        }
    }

    public static void portal(ServerLevel level, Vec3 at) {
        HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.NEAR.with(() ->
                new PacketDistributor.TargetPoint(at.x, at.y, at.z, 96, level.dimension())),
                new ClientboundHerobrinePortalFx(at));
    }

    public static boolean teleport(ServerLevel level, HerobrineEntity god, Vec3 destination) {
        if (!level.hasChunkAt(BlockPos.containing(destination))
                || !level.getWorldBorder().isWithinBounds(BlockPos.containing(destination))
                || !level.noCollision(god, god.getBoundingBox().move(destination.subtract(god.position())))) return false;
        if (!RealmProgression.inRealm(god) && TransporterFragmentItem.spawnLinkedPortalPair(level, god, god.position(), destination) != 2) return false;
        PortalEntity.markTeleportCooldown(god);
        god.teleportTo(destination.x, destination.y, destination.z);
        god.setDeltaMovement(Vec3.ZERO);
        return true;
    }

    public static void pillars(ServerLevel level, HerobrineEntity god, LivingEntity target) {
        BlockState state = HerobrineVesselsModBlocks.OBSIDIAN_BLOCK.get().defaultBlockState();
        HerobrineUtil.summonObsidianPillarAtTarget(level, god, state);
        double phase = god.getRandom().nextDouble() * Math.PI * 2;
        for (int i = 0; i < 8; i++) {
            double angle = phase + i * Math.PI / 4;
            BlockPos column = target.blockPosition().offset((int)Math.round(Math.cos(angle) * 4), 0,
                    (int)Math.round(Math.sin(angle) * 4));
            if (!level.hasChunkAt(column)) continue;
            BlockPos base = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            if (Math.abs(base.getY() - target.getY()) > 8) continue;
            for (int y = 0; y < 12; y++) {
                final BlockPos place = base.above(y);
                new DelayedTask(y + 1) {
                    @Override public void run() {
                        if (god.isRemoved() || god.phase() != 1 || god.level() != level || !level.hasChunkAt(place)
                                || !level.getWorldBorder().isWithinBounds(place) || level.isOutsideBuildHeight(place)) return;
                        HerobrineUtil.placeIfReplaceable(level, place, state, god);
                    }
                };
            }
        }
    }

    public static void weapons(ServerLevel level, HerobrineEntity god, LivingEntity target) {
        boolean swordPresent=false, axePresent=false;
        // Inspect all loaded entities, so moving away/recasting cannot bypass the pair limit.
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof NullWeapon weapon && !weapon.isRemoved() && weapon.isGodSummon(god)) {
                if (weapon.getMainHandItem().is(Items.NETHERITE_SWORD)) { if(swordPresent) weapon.discard(); else swordPresent=true; }
                else { if(axePresent) weapon.discard(); else axePresent=true; }
                if(!weapon.isRemoved()) god.getPersistentData().putUUID(weapon.godOwnerSlot(),weapon.getUUID());
            }
        }
        for (boolean sword : new boolean[]{true,false}) {
            if (sword ? swordPresent : axePresent) continue;
            NullWeapon weapon=sword ? HerobrineVesselsModEntities.NULL_SWORD.get().create(level)
                    : HerobrineVesselsModEntities.NULL_AXE.get().create(level);
            if(weapon==null) continue;
            weapon.moveTo(god.getX(),god.getY()+1,god.getZ());
            weapon.finalizeSpawn(level,level.getCurrentDifficultyAt(weapon.blockPosition()),MobSpawnType.MOB_SUMMONED,null,null);
            ItemStack stack=new ItemStack(sword ? Items.NETHERITE_SWORD : Items.NETHERITE_AXE);
            stack.enchant(Enchantments.SHARPNESS,2+god.getRandom().nextInt(4));
            weapon.setItemSlot(EquipmentSlot.MAINHAND,stack);
            weapon.prepareGodCast(god, target, RigAnimationSpecs.get(RigAnimationId.HEROBRINE_GOD_SWING_HANDS).durationTicks());
            if(level.addFreshEntity(weapon)) god.getPersistentData().putUUID(weapon.godOwnerSlot(),weapon.getUUID());
        }
    }

    public static void spikes(ServerLevel level, HerobrineEntity god, LivingEntity target, int pattern) {
        if (!level.getEntitiesOfClass(VesselSpikeEntity.class, god.getBoundingBox().inflate(128),
                spike -> spike.isOwnedBy(god)).isEmpty()) return;
        Vec3 direction=target.position().subtract(god.position()).multiply(1,0,1).normalize();
        if(direction.lengthSqr()<.01) direction=new Vec3(0,0,1);
        float yaw=(float)Math.toDegrees(Math.atan2(-direction.x,direction.z));
        // Five clusters advance every two ticks; the second model erupts across one wider field.
        Vec3 origin=target.position().subtract(direction.scale(8));
        int count=pattern==1 ? 5 : 1;
        for(int i=0;i<count;i++) {
            Vec3 at=pattern==1 ? origin.add(direction.scale(2+i*3)) : target.position();
            BlockPos column=BlockPos.containing(at);
            if(!level.hasChunkAt(column)) continue;
            BlockPos ground=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,column);
            if(Math.abs(ground.getY()-target.getY())>8 || !level.getWorldBorder().isWithinBounds(ground)
                    || level.isOutsideBuildHeight(ground) || !level.getFluidState(ground.below()).isEmpty()
                    || level.getBlockState(ground.below()).getCollisionShape(level,ground.below()).isEmpty()) continue;
            VesselSpikeEntity spike=HerobrineVesselsModEntities.VESSEL_SPIKE.get().create(level);
            if(spike==null) continue;
            spike.begin(god,Vec3.atBottomCenterOf(ground),pattern,i*2,yaw);level.addFreshEntity(spike);
        }
    }

    public static void blackHole(ServerLevel level, HerobrineEntity god) {
        BlackHoleEntity existing = level.getEntitiesOfClass(BlackHoleEntity.class, god.getBoundingBox().inflate(96),
                hole -> hole.getOwnerLiving() == god).stream().findFirst().orElse(null);
        if (existing != null) {
            god.trackCastEffect(existing, Math.max(1, existing.getLifetime() - existing.tickCount + 1));
            return;
        }
        Vec3 hand = RigPoseSampler.sample(god, RigAnimationId.CAST_BACK, HerobrineEntity.BLACK_HOLE_RELEASE_TICK,
                RigColliderAnchor.LEFT_TOOL).origin();
        Vec3 forward = god.getLookAngle().multiply(1, 0, 1).normalize();
        BlackHoleEntity hole = new BlackHoleEntity(level, god, hand.add(forward.scale(1.2)));
        hole.setGodFalling();
        hole.setSizeMultiplier(2.5F);
        hole.setDamageMultiplier(2);
        hole.setLifetime(180);
        if (level.addFreshEntity(hole)) god.trackCastEffect(hole, hole.getLifetime() + 1);
    }

    public static boolean castEffectExpired(Entity effect) {
        var tag = effect.getPersistentData();
        return tag.contains(CAST_EFFECT_EXPIRY) && effect.level().getGameTime() >= tag.getLong(CAST_EFFECT_EXPIRY);
    }

    public static void finishCastEffect(Entity effect, UUID owner, Entity.RemovalReason reason) {
        if (reason.shouldDestroy() && owner != null && effect.level() instanceof ServerLevel level
                && level.getEntity(owner) instanceof HerobrineEntity god) god.finishCastEffect(effect.getUUID());
    }

    public static void clones(ServerLevel level, HerobrineEntity god, LivingEntity target) {
        if (RealmProgression.inRealm(god)) return;
        int active = level.getEntitiesOfClass(LivingEntity.class, god.getBoundingBox().inflate(128),
                e -> e.getPersistentData().hasUUID("GodSupportOwner")
                        && e.getPersistentData().getUUID("GodSupportOwner").equals(god.getUUID())).size();
        int count = Math.min(1 + god.getRandom().nextInt(3), 6 - active);
        for (int i = 0; i < count; i++) HerobrineUtil.spawnGodLowClone(level, god, target);
    }

    public static void stomp(ServerLevel level, HerobrineEntity god, LivingEntity target) {
        if (!level.getEntitiesOfClass(VesselColossusEntity.class, god.getBoundingBox().inflate(128),
                e -> e.isOwnedBy(god)).isEmpty()) return;
        BlockPos pos = target.blockPosition();
        if (!level.hasChunkAt(pos)) return;
        BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
        if (Math.abs(ground.getY() - target.getY()) > 8) return;
        VesselColossusEntity colossus = HerobrineVesselsModEntities.VESSEL_COLOSSUS.get().create(level);
        if (colossus == null) return;
        colossus.begin(god, Vec3.atBottomCenterOf(ground));
        level.addFreshEntity(colossus);
    }

    public static void dismiss(ServerLevel level, HerobrineEntity god) {
        // Only temporary weapons/effects; possessed entities and legacy block lifetimes are untouched.
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof GodHandObsidianEntity hand && hand.ownedBy(god)
                    || entity instanceof NullWeapon weapon && weapon.isGodSummon(god)
                    || entity instanceof VesselSpikeEntity spike && spike.isOwnedBy(god)
                    || entity instanceof VesselColossusEntity colossus && colossus.isOwnedBy(god)
                    || entity instanceof PortalEntity portal && god.getUUID().equals(portal.getOwnerUUID())
                    || entity instanceof BlackHoleEntity hole && hole.getOwnerLiving() == god) entity.discard();
        }
    }
}
