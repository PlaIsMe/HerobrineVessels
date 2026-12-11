package com.pla.herobrine_vessels.world;

import net.minecraft.core.HolderLookup;

import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import java.util.HashSet;
import java.util.Set;

/** Loaded-chunk-only decoration, with saved chunk IDs so covered flames never regenerate. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class RealmAtmosphere {
    private RealmAtmosphere() {}

    public static long hash(int x, int z) {
        long n = x * 341873128712L + z * 132897987541L + 0x5DEECE66DL;
        n = (n ^ (n >>> 30)) * 0xbf58476d1ce4e5b9L;
        n = (n ^ (n >>> 27)) * 0x94d049bb133111ebL;
        return n ^ (n >>> 31);
    }

    /** Stable jittered sites shared with the renderer; no client world seed is needed. */
    public static BlockPos fireSite(int chunkX, int chunkZ) {
        long h = hash(chunkX, chunkZ);
        if ((h & 7) > 2) return null;
        int x = chunkX * 16 + 3 + (int)((h >>> 8) % 10);
        int z = chunkZ * 16 + 3 + (int)((h >>> 16) % 10);
        if (Math.abs(x) < 8 && Math.abs(z) < 8) return null;
        return new BlockPos(x, VesselsRealm.FLOOR_Y, z);
    }

    @SubscribeEvent public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || level.dimension() != VesselsRealm.KEY || level.getGameTime() % 10 != 0) return;
        int budget = 24;
        Decorations data = data(level);
        int radius = Math.min(12, level.getServer().getPlayerList().getViewDistance());
        for (var player : level.players()) {
            ChunkPos center = player.chunkPosition();
            for (int ring = 0; ring <= radius; ring++) for (int dx = -ring; dx <= ring; dx++) for (int dz = -ring; dz <= ring; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                LevelChunk chunk = level.getChunkSource().getChunkNow(center.x + dx, center.z + dz);
                if (chunk == null || data.chunks.contains(chunk.getPos().toLong())
                        || !level.getWorldBorder().isWithinBounds(chunk.getPos().getMiddleBlockPosition(VesselsRealm.FLOOR_Y))) continue;
                decorate(level, chunk);
                if (--budget == 0) return;
            }
        }
    }

    public static void decorate(ServerLevel level, LevelChunk chunk) {
        if (level.dimension() != VesselsRealm.KEY) return;
        Decorations data = data(level);
        if (!data.chunks.add(chunk.getPos().toLong())) return;
        removeLegacyColumns(level, chunk.getPos());
        BlockPos site = fireSite(chunk.getPos().x, chunk.getPos().z);
        if (site != null && level.getWorldBorder().isWithinBounds(site) && level.isEmptyBlock(site)
                && level.getBlockState(site.below()).is(HerobrineVesselsModBlocks.VESSEL_FLOOR.get()))
            level.setBlockAndUpdate(site, HerobrineVesselsModBlocks.REALM_FIRE.get().defaultBlockState());
        data.setDirty();
    }

    private static Decorations data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Decorations::new, (tag, registries) -> Decorations.load(tag), null), "vessels_atmosphere");
    }

    private static final class Decorations extends SavedData {
        private final Set<Long> chunks = new HashSet<>();
        static Decorations load(CompoundTag tag) {
            Decorations data = new Decorations();
            for (long chunk : tag.getLongArray("Chunks")) data.chunks.add(chunk);
            return data;
        }
        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putLongArray("Chunks", chunks.stream().mapToLong(Long::longValue).toArray());
            return tag;
        }
    }

    private static void removeLegacyColumns(ServerLevel level, ChunkPos chunk) {
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            BlockPos foot = BlockPos.containing(Math.cos(angle) * 36, VesselsRealm.FLOOR_Y, Math.sin(angle) * 36);
            if (!new ChunkPos(foot).equals(chunk)) continue;
            int height = 4 + i % 3;
            boolean matches = level.getBlockState(foot.below()).is(HerobrineVesselsModBlocks.VESSEL_FLOOR.get())
                    && level.getBlockState(foot.above(height - 1)).is(Blocks.NETHERRACK)
                    && (level.isEmptyBlock(foot.above(height)) || level.getBlockState(foot.above(height)).is(Blocks.FIRE));
            for (int y = 0; y < height - 1; y++) matches &= level.getBlockState(foot.above(y)).is(Blocks.OBSIDIAN);
            if (matches) for (int y = height; y >= 0; y--) level.setBlockAndUpdate(foot.above(y), Blocks.AIR.defaultBlockState());
        }
    }
}
