package com.pla.herobrine_vessels.clazz;

import com.pla.annoyinglib.bossbar.BossBarStyle;
import com.pla.annoyinglib.bossbar.StyledBossBar;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public abstract class VesselBossMob extends HerobrineMob {
    @Nullable private final StyledBossBar healthBar;

    protected VesselBossMob(EntityType<? extends Monster> type, Level level, BossBarStyle style) {
        super(type, level);
        healthBar = level.isClientSide ? null : new StyledBossBar(type.getDescription(), StyledBossBar.Mode.HEALTH, style);
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        if (healthBar != null) healthBar.setName(getName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (healthBar != null && isAlive()) {
            healthBar.updateHealth(getHealth(), getMaxHealth());
            healthBar.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (healthBar != null) healthBar.removePlayer(player);
    }

    @Override
    public void tick() {
        super.tick();
        if (healthBar != null) healthBar.updateHealth(getHealth(), getMaxHealth());
    }

    @Override
    public void remove(RemovalReason reason) {
        if (healthBar != null) healthBar.removeAllPlayers();
        super.remove(reason);
    }
}
