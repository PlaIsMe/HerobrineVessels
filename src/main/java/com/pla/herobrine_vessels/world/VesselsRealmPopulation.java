package com.pla.herobrine_vessels.world;

import net.minecraft.world.entity.LivingEntity;

import net.neoforged.neoforge.event.tick.EntityTickEvent;

import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.LowHerobrineCloneEntity;
import com.pla.herobrine_vessels.entity.LowShadowHerobrineCloneEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.herobrine_vessels.util.HerobrineUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** An exploration crowd with no lifetime population cap and no saved ambient entities. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class VesselsRealmPopulation {
    private static final Map<ServerLevel, Set<Long>> POPULATED = new HashMap<>();
    private VesselsRealmPopulation() {}

    public static void reset(ServerLevel level) { POPULATED.remove(level); }

    public static boolean isAmbient(Entity entity) {
        return entity.level().dimension() == VesselsRealm.KEY
                && entity.getPersistentData().getBoolean("VesselRealmResident")
                && !entity.getPersistentData().hasUUID(RealmProgression.ENCOUNTER)
                && !PlayerPossession.isVessel(entity)
                && !HerobrineInvasion.isMember(entity)
                && !entity.getPersistentData().hasUUID("TrueHerobrineMaster");
    }

    @SubscribeEvent public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || level.dimension() != VesselsRealm.KEY || level.getGameTime() % 20 != 0) return;
        RealmProgression progress = RealmProgression.get(level.getServer());
        if (progress.battleActive() || progress.isDefeated()) return;
        Set<Long> populated = POPULATED.computeIfAbsent(level, key -> new HashSet<>());
        int budget = 12; // Smooth newly loaded groups over several ticks, never load a chunk for the crowd.
        for (var player : level.players()) {
            ChunkPos center = player.chunkPosition();
            for (int ring = 0; ring <= 3; ring++) for (int dx = -ring; dx <= ring; dx++) for (int dz = -ring; dz <= ring; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                ChunkPos chunk = new ChunkPos(center.x + dx, center.z + dz);
                if (populated.contains(chunk.toLong()) || !level.hasChunk(chunk.x, chunk.z)
                        || !level.getWorldBorder().isWithinBounds(chunk.getMiddleBlockPosition(VesselsRealm.FLOOR_Y))) continue;
                populate(level, chunk);
                populated.add(chunk.toLong());
                if (--budget <= 0) return;
            }
        }
    }

    private static AABB area(ServerLevel level, ChunkPos chunk) {
        return new AABB(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ(),
                chunk.getMaxBlockX() + 1, level.getMaxBuildHeight(), chunk.getMaxBlockZ() + 1);
    }

    private static void populate(ServerLevel level, ChunkPos chunk) {
        if (!level.getEntitiesOfClass(Mob.class, area(level, chunk), VesselsRealmPopulation::isAmbient).isEmpty()) return;
        int count = level.random.nextInt(4) == 0 ? 2 : 1;
        for (int i = 0; i < count; i++) {
            BlockPos feet = new BlockPos(chunk.getMinBlockX() + 2 + level.random.nextInt(12), VesselsRealm.FLOOR_Y,
                    chunk.getMinBlockZ() + 2 + level.random.nextInt(12));
            if (!level.isEmptyBlock(feet) || !level.isEmptyBlock(feet.above())
                    || level.getBlockState(feet.below()).getCollisionShape(level, feet.below()).isEmpty()) continue;
            Mob clone = switch (level.random.nextInt(5)) {
                case 0 -> HerobrineVesselsModEntities.HEROBRINE_CLONE.get().create(level);
                case 1 -> HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get().create(level);
                case 2 -> HerobrineVesselsModEntities.SHADOW_HEROBRINE_CLONE.get().create(level);
                case 3 -> HerobrineVesselsModEntities.HEROBRINE_7.get().create(level);
                default -> HerobrineVesselsModEntities.LOW_HEROBRINE_CLONE.get().create(level);
            };
            if (clone == null) continue;
            clone.moveTo(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, level.random.nextFloat() * 360, 0);
            clone.getPersistentData().putBoolean("VesselRealmResident", true);
            if (clone instanceof LowHerobrineCloneEntity || clone instanceof LowShadowHerobrineCloneEntity)
                HerobrineUtil.equipLowCloneGear(clone, level.random);
            clone.finalizeSpawn(level, level.getCurrentDifficultyAt(feet), MobSpawnType.COMMAND, null);
            clone.setNoAi(false);
            clone.setPersistenceRequired();
            level.addFreshEntity(clone);
        }
    }

    @SubscribeEvent public static void unload(ChunkEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != VesselsRealm.KEY) return;
        ChunkPos chunk = event.getChunk().getPos();
        Runnable cleanup = () -> {
            Set<Long> populated = POPULATED.get(level);
            if (populated != null) populated.remove(chunk.toLong());
            // Visible residents can be discarded immediately; hidden residents are
            // removed by vanilla's normal entity-unload loop without writing NBT.
            for (Mob mob : level.getEntitiesOfClass(Mob.class, area(level, chunk), VesselsRealmPopulation::isAmbient)) mob.discard();
        };
        if (level.getServer().isSameThread()) cleanup.run(); else level.getServer().execute(cleanup);
    }

    @SubscribeEvent public static void fallen(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity livingEntity)) return;
        if (!livingEntity.level().isClientSide && isAmbient(livingEntity)
                && livingEntity.getY() < VesselsRealm.FLOOR_Y - 2) livingEntity.discard();
    }

    @SubscribeEvent public static void stop(ServerStoppedEvent event) { POPULATED.clear(); }
}
