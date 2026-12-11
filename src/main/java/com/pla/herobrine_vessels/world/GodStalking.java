package com.pla.herobrine_vessels.world;

import net.minecraft.core.HolderLookup;

import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.config.HerobrineVesselsConfig;
import com.pla.herobrine_vessels.entity.HerobrineWatcherEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import java.util.Collection;
import java.util.List;

/** Random, bounded sightings independent of AnnoyingLib/vanilla difficulty. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class GodStalking extends SavedData {
    private static final String MESSAGE = "commands.herobrine_vessels.stalk.";
    private long nextCheck = -1;
    private HerobrineWatcherEntity active;
    public static GodStalking load(CompoundTag tag) {
        GodStalking data = new GodStalking(); data.nextCheck = tag.getLong("NextCheck"); return data;
    }
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) { tag.putLong("NextCheck", nextCheck); return tag; }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getTickCount() % 20 != 0) return;
        get(server).update(server);
    }

    private static GodStalking get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(GodStalking::new, (tag, registries) -> GodStalking.load(tag), null), "herobrine_god_stalking");
    }

    public static int trigger(CommandSourceStack source, Collection<? extends Entity> targets) {
        MinecraftServer server = source.getServer();
        if (!canStalk(server)) return fail(source, "unavailable");
        GodStalking stalking = get(server);
        if (stalking.hasActiveSighting()) return fail(source, "already_active");

        boolean eligible = false;
        for (Entity target : targets) {
            if (!(target instanceof ServerPlayer player) || !canWatch(player)) continue;
            eligible = true;
            stalking.active = spawn(player);
            if (stalking.active != null) {
                source.sendSuccess(() -> Component.translatable(MESSAGE + "success", player.getDisplayName()), false);
                return 1;
            }
        }
        return fail(source, eligible ? "no_location" : "no_target");
    }

    private static int fail(CommandSourceStack source, String reason) {
        source.sendFailure(Component.translatable(MESSAGE + reason));
        return 0;
    }

    private boolean hasActiveSighting() {
        return active != null && !active.isRemoved();
    }

    private static boolean canStalk(MinecraftServer server) {
        RealmProgression progression = RealmProgression.get(server);
        return progression.canSpawnGod() && !progression.battleActive();
    }

    private static boolean canWatch(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator() && !PlayerPossession.isPossessed(player)
                && player.level().dimension() == Level.OVERWORLD && player.level().canSeeSky(player.blockPosition());
    }

    private void schedule(MinecraftServer server) {
        double min = Math.min(HerobrineVesselsConfig.GOD_STALKING_MIN_MINUTES.get(), HerobrineVesselsConfig.GOD_STALKING_MAX_MINUTES.get());
        double max = Math.max(HerobrineVesselsConfig.GOD_STALKING_MIN_MINUTES.get(), HerobrineVesselsConfig.GOD_STALKING_MAX_MINUTES.get());
        nextCheck = server.overworld().getGameTime() + Math.round((min + server.overworld().random.nextDouble() * (max - min)) * 1200);
        setDirty();
    }
    private void update(MinecraftServer server) {
        if (!canStalk(server)) {
            if (active != null) { active.discard(); active = null; }
            return;
        }
        if (hasActiveSighting()) return;
        active = null;
        if (nextCheck < 0) { schedule(server); return; }
        if (server.overworld().getGameTime() < nextCheck) return;
        schedule(server);
        if (server.overworld().random.nextDouble() >= HerobrineVesselsConfig.GOD_STALKING_CHANCE.get()) return;
        List<ServerPlayer> players = server.getPlayerList().getPlayers().stream()
                .filter(GodStalking::canWatch).toList();
        if (!players.isEmpty()) active = spawn(players.get(server.overworld().random.nextInt(players.size())));
    }
    public static HerobrineWatcherEntity spawn(ServerPlayer player) {
        var level = player.serverLevel();
        if (!canStalk(player.server)) return null;
        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2, radius = 28 + level.random.nextDouble() * 16;
            double x = player.getX() + Math.cos(angle) * radius, z = player.getZ() + Math.sin(angle) * radius;
            BlockPos column = BlockPos.containing(x, player.getY(), z);
            if (!level.hasChunkAt(column) || !level.getWorldBorder().isWithinBounds(column)) continue;
            double y = Math.max(player.getY() + 9 + level.random.nextInt(9),
                    level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ()) + 6);
            if (y > player.getY() + 26 || y + 3 >= level.getMaxBuildHeight()) continue;
            Vec3 at = new Vec3(x, y, z), eyes = at.add(0, 1.6, 0);
            if (!HerobrineWatcherEntity.clearView(player, eyes)) continue;
            // Avoid materializing in anyone's current view, including another player's.
            if (level.players().stream().anyMatch(p -> !p.isSpectator()
                    && (p.distanceToSqr(at) < 16 * 16 || HerobrineWatcherEntity.lookingAt(p, eyes, .70)))) continue;
            HerobrineWatcherEntity watcher = HerobrineVesselsModEntities.HEROBRINE_WATCHER.get().create(level);
            if (watcher == null) return null;
            watcher.moveTo(x, y, z); watcher.watch(player);
            if (!level.noCollision(watcher) || !level.getWorldBorder().isWithinBounds(watcher.getBoundingBox())) continue;
            if (level.addFreshEntity(watcher)) return watcher;
        }
        return null;
    }
}
