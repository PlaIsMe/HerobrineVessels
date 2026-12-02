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
import net.minecraftforge.network.PacketDistributor;

public final class RealmCinematicShots {
    private static final int POSSESSION_CAMERA_TICKS = HerobrineTransformation.DURATION_TICKS + 68;

    public static void send(ServerPlayer player, Entity subject, Vec3 focus, int kind, int ticks) {
        int approach = kind == 0 || kind == ClientboundRealmCinematic.POSSESSION ? 8 : 20;
        HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player),
                new ClientboundRealmCinematic(new ClientboundCinematicCamera(subject.level().dimension().location(),
                        subject.getId(), subject.getUUID(), focus, subject.getYRot(), ticks, approach, kind == 2), kind));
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
    public static void departure(LivingEntity god) {
        if (!(god.level() instanceof ServerLevel level)) return;
        for (ServerPlayer player : level.players()) if (player.isAlive() && player.distanceToSqr(god)<48*48)
            send(player,god,god.position().add(0,1,0),2,90);
    }
}
