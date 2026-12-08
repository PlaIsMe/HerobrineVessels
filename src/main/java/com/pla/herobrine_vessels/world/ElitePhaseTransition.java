package com.pla.herobrine_vessels.world;

import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.herobrine_vessels.network.ClientboundRealmCinematic;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/** The server owns the transition; each viewer owns only its optional camera. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class ElitePhaseTransition {
    private ElitePhaseTransition() {}

    public static void start(HerobrineMob actor) {
        if (actor.level() instanceof ServerLevel server)
            RealmCinematicShots.focusNearby(server, actor.getId(), actor.getUUID(), actor.getEyePosition(),
                    actor.getYRot(), 48, RigAnimationSpecs.ELITE_PHASE_SCENE_TICKS, 2,
                    ClientboundRealmCinematic.ELITE_SECOND_FORM);
    }

    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof HerobrineMob actor
                && actor.isElitePhaseTransition() && actor.elitePhaseElapsed() < RigAnimationSpecs.ELITE_PHASE_SCENE_TICKS
                && viewer.distanceToSqr(actor) <= 48 * 48) {
            HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> viewer),
                    new ClientboundRealmCinematic(new ClientboundCinematicCamera(actor.level().dimension().location(),
                            actor.getId(), actor.getUUID(), actor.getEyePosition(), actor.getYRot(),
                            RigAnimationSpecs.ELITE_PHASE_SCENE_TICKS, 2, true), ClientboundRealmCinematic.ELITE_SECOND_FORM));
        }
    }
}
