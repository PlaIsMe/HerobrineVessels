package com.pla.herobrine_vessels.spawnhandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** Shared natural/command arrival search. Never loads or generates a target chunk. */
public final class HerobrineInvasionArrival {
    public enum Target { ANY, PLAYER, VILLAGE }
    public record Landing(Vec3 center, float yaw) {}
    public record SearchResult(@Nullable Landing landing, boolean targetsFound, @Nullable UUID targetId, Vec3 anchor) {}
    private record Anchor(Vec3 position, @Nullable UUID entityId) {}

    private HerobrineInvasionArrival() {}

    public static SearchResult find(ServerLevel level, Vec3 origin, Target target) {
        List<Anchor> targets = new ArrayList<>();
        if (target == Target.VILLAGE) {
            level.getPoiManager().getInRange(type -> type.is(PoiTypeTags.VILLAGE), BlockPos.containing(origin),
                    128, PoiManager.Occupancy.IS_OCCUPIED)
                    .filter(poi -> level.hasChunkAt(poi.getPos()) && level.isVillage(poi.getPos()))
                    .forEach(poi -> targets.add(new Anchor(Vec3.atBottomCenterOf(poi.getPos()), null)));
        } else {
            AABB area = new AABB(origin, origin).inflate(128.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive()
                    && (entity instanceof Player player && !player.isSpectator()
                    || target == Target.ANY && entity instanceof Villager))) {
                targets.add(new Anchor(entity.position(), entity.getUUID()));
            }
        }
        Collections.shuffle(targets, new Random(level.random.nextLong()));
        for (Anchor anchor : targets) {
            Landing landing = findAround(level, anchor.position());
            if (landing != null) return new SearchResult(landing, true, anchor.entityId(), anchor.position());
        }
        return new SearchResult(null, !targets.isEmpty(), null, origin);
    }

    /** Sample every compass sector before choosing, so the first usable direction cannot bias the arrival. */
    @Nullable
    public static Landing findAround(ServerLevel level, Vec3 anchor) {
        List<Landing> candidates = new ArrayList<>();
        double rotation = level.random.nextDouble() * Math.PI * 2.0D;
        for (int sector = 0; sector < 8; sector++) {
            for (int attempt = 0; attempt < 8; attempt++) {
                double angle = rotation + (sector + level.random.nextDouble()) * Math.PI / 4.0D;
                double distance = 8.0D + level.random.nextDouble() * 10.0D;
                int x = Mth.floor(anchor.x + Math.cos(angle) * distance);
                int z = Mth.floor(anchor.z + Math.sin(angle) * distance);
                if (!level.hasChunkAt(new BlockPos(x, level.getMinBuildHeight(), z))) continue;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos feet = new BlockPos(x, y, z);
                if (!isAvailableSurface(level, feet)) continue;
                Vec3 center = Vec3.atBottomCenterOf(feet);
                float yaw = (float) Math.toDegrees(Math.atan2(-(anchor.x - center.x), anchor.z - center.z));
                candidates.add(new Landing(center, yaw));
                break;
            }
        }
        return candidates.isEmpty() ? null : candidates.get(level.random.nextInt(candidates.size()));
    }

    public static boolean isAvailableSurface(ServerLevel level, BlockPos center) {
        return isSafeSurface(level, center) && level.getEntitiesOfClass(LivingEntity.class,
                new AABB(center).inflate(3.0D, 2.0D, 3.0D),
                entity -> entity.isAlive() && (entity instanceof Player player && !player.isSpectator() || entity instanceof Villager)).isEmpty();
    }

    public static boolean isSafeSurface(ServerLevel level, BlockPos center) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos feet = center.offset(dx, 0, dz);
                if (!level.hasChunkAt(feet) || !level.getWorldBorder().isWithinBounds(feet)
                        || feet.getY() < level.getMinBuildHeight() || feet.getY() + 2 >= level.getMaxBuildHeight()
                        || level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ()) != feet.getY()
                        || !level.canSeeSky(feet)
                        || !level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)
                        || !level.isEmptyBlock(feet) || !level.isEmptyBlock(feet.above()) || !level.isEmptyBlock(feet.above(2))) return false;
            }
        }
        return true;
    }
}
