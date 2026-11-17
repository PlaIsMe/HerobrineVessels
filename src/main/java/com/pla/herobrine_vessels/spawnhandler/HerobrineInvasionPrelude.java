package com.pla.herobrine_vessels.spawnhandler;
import com.pla.herobrine_vessels.world.RealmProgression;

import com.pla.annoyinglib.clazz.Difficulty;
import com.pla.annoyinglib.util.CinematicCamera;
import com.pla.annoyinglib.util.ProgressionUtil;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import com.pla.herobrine_vessels.network.ClientboundInvasionCountdown;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Server-clock staging. Greg stays vulnerable until the actual invasion arrival. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class HerobrineInvasionPrelude {
    public static final int WARNING_TICKS = 600;
    public static final int COMMAND_TICKS = 100;
    public static final int CAMERA_LEAD_TICKS = 20;
    // New command Gregs have no entity tick until they actually enter the world.
    private static final Map<UUID, HerobrineInvasionPrelude> DEFERRED_SPAWNS = new HashMap<>();
    private final HerobrineGregEntity greg;
    private final Set<UUID> viewers = new HashSet<>();
    private long opensAt = -1;
    private Vec3 anchor = Vec3.ZERO;
    private UUID targetId;
    private HerobrineInvasionArrival.Landing landing;
    private boolean fixedLanding, natural, cameraStarted, resume;
    private boolean spawnAtArrival;
    private int warningTicks = WARNING_TICKS;
    private int lastSecond = -1;

    public HerobrineInvasionPrelude(HerobrineGregEntity greg) { this.greg = greg; }
    public boolean pending() { return opensAt >= 0; }

    public boolean schedule(HerobrineInvasionArrival.SearchResult target, boolean natural, boolean fixedLanding) {
        return schedule(target, natural, fixedLanding, WARNING_TICKS, false);
    }

    public boolean scheduleCommand(HerobrineInvasionArrival.SearchResult target, boolean spawnAtArrival) {
        if (!schedule(target, false, true, COMMAND_TICKS, spawnAtArrival)) return false;
        tick(); // Send 5 immediately, without spawning or ticking the detached Greg entity.
        return pending();
    }

    private boolean schedule(HerobrineInvasionArrival.SearchResult target, boolean natural, boolean fixedLanding,
                             int warningTicks, boolean spawnAtArrival) {
        if (greg.level() instanceof ServerLevel server && RealmProgression.get(server.getServer()).isDefeated()) return false;
        if (!(greg.level() instanceof ServerLevel level) || target.landing() == null || pending()) return false;
        this.landing = target.landing();
        this.anchor = target.anchor();
        this.targetId = target.targetId();
        this.fixedLanding = fixedLanding;
        this.natural = natural;
        this.warningTicks = warningTicks;
        this.spawnAtArrival = spawnAtArrival;
        opensAt = level.getGameTime() + warningTicks;
        cameraStarted = false;
        lastSecond = -1;
        viewers.clear();
        if (spawnAtArrival) DEFERRED_SPAWNS.put(greg.getUUID(), this);
        if (warningTicks == WARNING_TICKS) notice(level, "event.herobrine_vessels.invasion_warning");
        return true;
    }

    public static boolean isAwaitingSpawn(ServerLevel level, UUID id) {
        HerobrineInvasionPrelude prelude = DEFERRED_SPAWNS.get(id);
        return prelude != null && prelude.greg.level() == level && prelude.pending();
    }

    public static boolean isAwaitingSpawn(UUID id) {
        return DEFERRED_SPAWNS.containsKey(id);
    }

    @SubscribeEvent
    public static void tickDeferredSpawns(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END)
            for (HerobrineInvasionPrelude prelude : new ArrayList<>(DEFERRED_SPAWNS.values())) prelude.tick();
    }

    @SubscribeEvent
    public static void stop(ServerStoppingEvent event) {
        for (HerobrineInvasionPrelude prelude : new ArrayList<>(DEFERRED_SPAWNS.values())) prelude.cancel();
    }

    public void tick() {
        if (!pending() || !(greg.level() instanceof ServerLevel level)) return;
        if (RealmProgression.get(level.getServer()).isDefeated() || !greg.isAlive() || greg.getHealth() <= 2 || greg.isHooked()
                || !ProgressionUtil.isDifficulty(level.getServer(), Difficulty.HARD)
                || natural && greg.isDay(level)) { cancel(); return; }
        if (resume) {
            // Never resume a saved cutscene half-way through, or spawn immediately after chunk loading.
            resume = false;
            opensAt = level.getGameTime() + warningTicks;
            cameraStarted = false;
            lastSecond = -1;
            if (warningTicks == WARNING_TICKS) notice(level, "event.herobrine_vessels.invasion_warning");
        }
        long remaining = opensAt - level.getGameTime();
        if (remaining <= 100 && lastSecond < 0) {
            if (targetId != null) {
                Entity target = level.getEntity(targetId);
                if (target == null || !target.isAlive() || target instanceof Player player && player.isSpectator()) { cancel(); return; }
                anchor = target.position();
            }
            if (!fixedLanding) landing = HerobrineInvasionArrival.findAround(level, anchor);
            if (landing == null || !HerobrineInvasionArrival.isAvailableSurface(level, BlockPos.containing(landing.center()))) { cancel(); return; }
        }
        if (remaining > 0 && remaining <= 100) {
            int second = (int) ((remaining + 19) / 20);
            if (second != lastSecond) { lastSecond = second; sendCountdown(level, opensAt); }
        }
        if (remaining <= CAMERA_LEAD_TICKS && !cameraStarted) {
            if (!HerobrineInvasionArrival.isAvailableSurface(level, BlockPos.containing(landing.center()))) { cancel(); return; }
            cameraStarted = true;
            CinematicCamera.focusNearby(greg, landing.center().add(0, 1.2D, 0), landing.yaw(), 30.0D,
                    140, CAMERA_LEAD_TICKS);
        }
        if (remaining <= 0) {
            if (!HerobrineInvasionArrival.isAvailableSurface(level, BlockPos.containing(landing.center()))) { cancel(); return; }
            boolean created = spawnAtArrival;
            if (created) {
                greg.moveTo(landing.center().x, landing.center().y, landing.center().z, landing.yaw(), 0.0F);
                greg.finalizeSpawn(level, level.getCurrentDifficultyAt(greg.blockPosition()), MobSpawnType.COMMAND, null, null);
                if (greg.isRemoved() || !level.addFreshEntity(greg)) { cancel(); return; }
                DEFERRED_SPAWNS.remove(greg.getUUID());
                spawnAtArrival = false;
                GregData.get(level).setDirty(); // The reserved UUID can now be persisted as a live Greg.
            }
            opensAt = -1;
            if (greg.beginInvasionArrival(landing)) sendCountdown(level, 0); // Hide the digit, keep the camera running.
            else {
                sendCountdown(level, -1);
                notice(level, "event.herobrine_vessels.invasion_cancelled");
                if (created) greg.discard();
            }
            viewers.clear();
        }
    }

    public void cancel() {
        if (!pending()) return;
        opensAt = -1;
        if (greg.level() instanceof ServerLevel level) {
            sendCountdown(level, -1);
            notice(level, "event.herobrine_vessels.invasion_cancelled");
            if (spawnAtArrival) GregData.get(level).releaseIfMatches(level, greg.getUUID());
        }
        if (spawnAtArrival) {
            DEFERRED_SPAWNS.remove(greg.getUUID());
            spawnAtArrival = false;
        }
        viewers.clear();
    }

    private void collectViewers(ServerLevel level) {
        Vec3 center = landing == null ? anchor : landing.center();
        for (ServerPlayer player : level.players())
            if (player.isAlive() && !player.isSpectator() && player.distanceToSqr(center) <= 30 * 30) viewers.add(player.getUUID());
    }

    private void notice(ServerLevel level, String key) {
        collectViewers(level);
        for (UUID id : viewers) {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
            if (player != null && player.serverLevel() == level)
                player.sendSystemMessage(Component.translatable(key).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    private void sendCountdown(ServerLevel level, long deadline) {
        collectViewers(level);
        for (UUID id : viewers) {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
            if (player != null && player.serverLevel() == level)
                HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player),
                        new ClientboundInvasionCountdown(level.dimension().location(), greg.getUUID(), deadline));
        }
    }

    public void save(CompoundTag entityTag) {
        if (!pending()) return;
        CompoundTag tag = new CompoundTag();
        tag.putLong("OpensAt", opensAt);
        tag.putInt("WarningTicks", warningTicks);
        tag.putDouble("AnchorX", anchor.x); tag.putDouble("AnchorY", anchor.y); tag.putDouble("AnchorZ", anchor.z);
        if (targetId != null) tag.putUUID("Target", targetId);
        tag.putBoolean("Natural", natural); tag.putBoolean("Fixed", fixedLanding);
        if (landing != null) {
            tag.putDouble("X", landing.center().x); tag.putDouble("Y", landing.center().y); tag.putDouble("Z", landing.center().z);
            tag.putFloat("Yaw", landing.yaw());
        }
        entityTag.put("InvasionPrelude", tag);
    }

    public void load(CompoundTag entityTag) {
        if (!entityTag.contains("InvasionPrelude", CompoundTag.TAG_COMPOUND)) return;
        CompoundTag tag = entityTag.getCompound("InvasionPrelude");
        opensAt = tag.getLong("OpensAt");
        warningTicks = tag.getInt("WarningTicks") == COMMAND_TICKS ? COMMAND_TICKS : WARNING_TICKS;
        anchor = new Vec3(tag.getDouble("AnchorX"), tag.getDouble("AnchorY"), tag.getDouble("AnchorZ"));
        targetId = tag.hasUUID("Target") ? tag.getUUID("Target") : null;
        natural = tag.getBoolean("Natural"); fixedLanding = tag.getBoolean("Fixed");
        landing = new HerobrineInvasionArrival.Landing(new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z")), tag.getFloat("Yaw"));
        resume = true;
    }
}
