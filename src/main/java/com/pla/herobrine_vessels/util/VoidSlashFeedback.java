package com.pla.herobrine_vessels.util;

import com.pla.annoyinglib.init.AnnoyingLibModSounds;
import com.pla.herobrine_vessels.world.VoidSlashTerrain;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public final class VoidSlashFeedback {
    private static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(0.38F, 0.025F, 0.72F), 1.0F);
    private VoidSlashFeedback() {}

    public static void cut(ServerLevel level, Vec3 origin, Vec3 forward, List<VoidSlashTerrain.Cell> cells) {
        Vec3 normal = VoidSlashTerrain.normal(forward);
        int soundCount = 0, particleCount = 0;
        for (VoidSlashTerrain.Cell cell : cells) {
            Vec3 center = Vec3.atCenterOf(cell.pos());
            double distance = center.subtract(origin).dot(normal);
            if (Math.abs(distance) > 0.85) continue;
            Vec3 seam = center.subtract(normal.scale(distance));
            if (particleCount++ < 70) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, cell.state()), seam.x, seam.y, seam.z,
                        2, 0.2, 0.08, 0.2, 0.08);
                level.sendParticles(VIOLET, seam.x, seam.y, seam.z, 2, 0.12, 0.06, 0.12, 0.03);
            }
            // Cluster material sounds instead of firing hundreds of simultaneous samples.
            if (soundCount < 6 && particleCount % 8 == 1) {
                var sound = cell.state().getSoundType(level, cell.pos(), null);
                level.playSound(null, seam.x, seam.y, seam.z, sound.getBreakSound(), SoundSource.BLOCKS, 0.75F, 0.65F);
                soundCount++;
            }
        }
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 1.0F, 0.55F);
    }

    public static void merge(ServerLevel level, Vec3 point, boolean structure) {
        level.playSound(null, point.x, point.y, point.z, AnnoyingLibModSounds.GROUND_SLAM.get(), SoundSource.BLOCKS,
                structure ? 2.2F : 0.65F, structure ? 0.65F : 1.2F);
        if (structure) level.playSound(null, point.x, point.y, point.z, SoundEvents.IRON_GOLEM_STEP, SoundSource.BLOCKS, 1.4F, 0.5F);
        for (int i = 0; i < (structure ? 40 : 16); i++) {
            double angle = i * Math.PI * 2 / (structure ? 40 : 16), radius = structure ? 3.4 : 0.7;
            level.sendParticles(VIOLET, point.x + Math.cos(angle) * radius, point.y + 0.06, point.z + Math.sin(angle) * radius,
                    1, 0.12, 0.1, 0.12, 0.02);
        }
        level.sendParticles(ParticleTypes.POOF, point.x, point.y, point.z, structure ? 28 : 8, structure ? 2.5 : 0.5, 0.15, structure ? 2.5 : 0.5, 0.08);
    }

    public static void mobCut(ServerLevel level, Vec3 point, double width) {
        level.playSound(null, point.x, point.y, point.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.0F, 0.6F);
        level.sendParticles(VIOLET, point.x, point.y, point.z, 20, width * 0.6, 0.06, width * 0.6, 0.08);
        level.sendParticles(ParticleTypes.ENCHANT, point.x, point.y, point.z, 12, width * 0.4, 0.1, width * 0.4, 0.15);
    }
}
