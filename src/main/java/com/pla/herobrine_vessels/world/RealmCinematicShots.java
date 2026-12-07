package com.pla.herobrine_vessels.world;

import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.network.ClientboundRealmCinematic;
import com.pla.herobrine_vessels.util.HerobrineTransformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import java.util.UUID;
import net.minecraftforge.network.PacketDistributor;

public final class RealmCinematicShots {
    private static final int POSSESSION_CAMERA_TICKS = HerobrineTransformation.DURATION_TICKS + 68;

    /** Typed external scenes let each viewer choose automatic entry before an actor even spawns. */
    public static void focusNearby(ServerLevel level, int subjectId, UUID subjectUuid, Vec3 focus, float facingYaw,
                                   double radius, int ticks, int approach, int kind) {
        if (!Double.isFinite(focus.x) || !Double.isFinite(focus.y) || !Double.isFinite(focus.z)
                || !Float.isFinite(facingYaw) || !Double.isFinite(radius)) return;
        double range = Mth.clamp(radius, 1, 64);
        int duration = Mth.clamp(ticks, 30, 1200);
        var message = new ClientboundRealmCinematic(new ClientboundCinematicCamera(level.dimension().location(),
                subjectId, subjectUuid, focus, facingYaw, duration, Mth.clamp(approach, 1, duration / 2), true), kind);
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isSpectator() && player.distanceToSqr(focus) <= range * range)
                HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }

    public static void send(ServerPlayer player, Entity subject, Vec3 focus, int kind, int ticks) {
        int approach = kind == 0 || kind == ClientboundRealmCinematic.POSSESSION ? 8 : 20;
        HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player),
                new ClientboundRealmCinematic(new ClientboundCinematicCamera(subject.level().dimension().location(),
                        subject.getId(), subject.getUUID(), focus, subject.getYRot(), ticks, approach, kind == 2 || kind == ClientboundRealmCinematic.GOD_DEATH), kind));
    }
    public static void possession(ServerPlayer player, LivingEntity vessel) {
        send(player, vessel, vessel.position().add(0, 1.1, 0), ClientboundRealmCinematic.POSSESSION,
                POSSESSION_CAMERA_TICKS);
    }
    public static void sinking(LivingEntity vessel) {
        if (!(vessel.level() instanceof ServerLevel level) || !vessel.getPersistentData().hasUUID(PlayerPossession.OWNER)) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(vessel.getPersistentData().getUUID(PlayerPossession.OWNER));
        if (player != null) send(player,vessel,vessel.position().add(0,1,0),0,40);
    }
    public static void death(LivingEntity god, int remainingTicks) {
        if (!(god.level() instanceof ServerLevel level)) return;
        for (ServerPlayer viewer : level.players()) {
            if (viewer.isAlive() && viewer.distanceToSqr(god) < 64 * 64)
                send(viewer, god, god.getEyePosition(), ClientboundRealmCinematic.GOD_DEATH, remainingTicks);
        }
    }

    public static void departure(LivingEntity god) {
        if (!(god.level() instanceof ServerLevel level)) return;
        for (ServerPlayer player : level.players()) if (player.isAlive() && player.distanceToSqr(god)<48*48)
            send(player,god,god.position().add(0,1,0),2,90);
    }
}
