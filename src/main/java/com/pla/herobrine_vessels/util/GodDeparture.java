package com.pla.herobrine_vessels.util;

import com.pla.herobrine_vessels.entity.HerobrineEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.ForgeEventFactory;

/** Bounded surface conversion. Summoned cage blocks keep their existing lifetime behavior. */
public final class GodDeparture {
    public static void corruptSurface(ServerLevel level, HerobrineEntity god, int age) {
        if (!ForgeEventFactory.getMobGriefingEvent(level, god)) return;
        // Spread a sparse, irregular scar below him over time; never force-load columns.
        double radius = Math.min(16, 3 + (age - 53) * .45);
        for (int i = 0; i < 8; i++) {
            double angle = god.getRandom().nextDouble() * Math.PI * 2;
            double distance = Math.sqrt(god.getRandom().nextDouble()) * radius;
            BlockPos column = BlockPos.containing(god.getX()+Math.cos(angle)*distance, god.getY(), god.getZ()+Math.sin(angle)*distance);
            if (!level.hasChunkAt(column) || !level.getWorldBorder().isWithinBounds(column)) continue;
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,column).below();
            if (surface.getY() > god.getY() || god.getY()-surface.getY() > 64) continue;
            var state = level.getBlockState(surface);
            if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()
                    || state.getDestroySpeed(level,surface)<0 || !state.isSolidRender(level,surface)) continue;
            level.setBlockAndUpdate(surface, (god.getRandom().nextBoolean()?Blocks.OBSIDIAN:Blocks.CRYING_OBSIDIAN).defaultBlockState());
        }
    }
}
