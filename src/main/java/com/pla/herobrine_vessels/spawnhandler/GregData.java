package com.pla.herobrine_vessels.spawnhandler;

import net.minecraft.core.HolderLookup;

import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class GregData extends SavedData {
    public static final String ID = "av_singleton_greg";
    private UUID activeId = null;
    private long claimTick = 0L;
    private static final long COOLDOWN_TICKS = 20L * 60L * 10L;

    public UUID getActiveId() {
        return activeId;
    }

    public static GregData get(ServerLevel serverLevel) {
        return serverLevel.getDataStorage().computeIfAbsent(new SavedData.Factory<>(GregData::new, (tag, registries) -> GregData.load(tag), null), ID);
    }

    public static GregData load(CompoundTag compoundTag) {
        GregData gregData = new GregData();
        if (compoundTag.hasUUID("activeId")) {
            gregData.activeId = compoundTag.getUUID("activeId");
        }
        if (compoundTag.contains("claimTick", Tag.TAG_LONG)) {
            gregData.claimTick = compoundTag.getLong("claimTick");
        }
        return gregData;
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag compoundTag, HolderLookup.Provider registries) {
        if (activeId != null) {
            compoundTag.putUUID("activeId", activeId);
        }
        compoundTag.putLong("claimTick", claimTick);
        return compoundTag;
    }

    private static long now(ServerLevel level) {
        return level.getGameTime();
    }

    public boolean isOccupied(ServerLevel serverLevel) {
        if (activeId != null) {
            if (HerobrineWorldEvents.pending(serverLevel, activeId, HerobrineWorldEvents.INVASION)) return true;
            Entity entity = serverLevel.getEntity(activeId);
            if (entity instanceof HerobrineGregEntity && entity.isAlive()) {
                return true;
            } else {
                activeId = null;
                setDirty();
                return false;
            }
        }
        if (claimTick <= 0L) return false;
        long elapsed = now(serverLevel) - claimTick;
        return elapsed < COOLDOWN_TICKS;
    }

    public boolean tryClaim(ServerLevel serverLevel, UUID id) {
        if (isOccupied(serverLevel)) {
            return false;
        }
        activeId = id;
        claimTick = now(serverLevel);
        setDirty();
        return true;
    }
    public void releaseIfMatches(ServerLevel serverLevel, UUID id) {
        if (activeId != null && activeId.equals(id)) {
            activeId = null;
            claimTick = now(serverLevel);
            setDirty();
        }
    }

    /** Operator-triggered invasions bypass only the natural-spawn cooldown, never an existing Greg claim. */
    public boolean tryClaimForCommand(ServerLevel serverLevel, UUID id) {
        if (activeId != null && !activeId.equals(id)) return false;
        activeId = id;
        claimTick = now(serverLevel);
        setDirty();
        return true;
    }
}
