package com.pla.herobrine_vessels.client;

import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.annoyinglib.client.animation.RigClientAnimationState;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.herobrine_vessels.client.engine.EliteSpiritStage;
import com.pla.herobrine_vessels.config.HerobrineVesselsClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Keeps a private realm presentation on the physical actor's original server clock. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class EliteSpiritCinematic {
    private record Pending(ClientboundCinematicCamera shot, long received) {}
    private static final Map<UUID, Pending> pending = new HashMap<>();
    private static final Map<UUID, EliteSpiritStage> stages = new HashMap<>();
    private EliteSpiritCinematic() {}

    public static void queue(ClientboundCinematicCamera shot) {
        var level = Minecraft.getInstance().level;
        if (level != null && !stages.containsKey(shot.subjectUuid()))
            pending.putIfAbsent(shot.subjectUuid(), new Pending(shot, level.getGameTime()));
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) { clear(); return; }
        ElitePhaseAudio.tick();
        for (var entity : mc.level.entitiesForRendering()) if (entity instanceof HerobrineMob actor && actor.isElitePhaseTransition()
                && actor.elitePhaseElapsed() < HerobrineMob.ELITE_PHASE_TOTAL_TICKS) {
            var active = RigClientAnimationState.getActive(actor, actor.tickCount);
            // The landing packet can arrive before the synchronized transition flag clears.
            if (active == null || active.animationId() != RigAnimationId.LANDING)
                RigClientAnimationState.synchronizeScene(actor, RigAnimationId.ELITE_PHASE_WORLD, actor.elitePhaseElapsed());
        }
        stages.entrySet().removeIf(entry -> {
            var stage = entry.getValue();
            if (!stage.valid() || !CinematicCameraController.hasScene(entry.getKey())) {
                CinematicCameraController.cancelForSubject(entry.getKey());
                stage.close(); return true;
            }
            return false;
        });
        pending.entrySet().removeIf(entry -> {
            var p = entry.getValue(); var shot = p.shot();
            if (!shot.dimension().equals(mc.level.dimension().location()) || mc.level.getGameTime() - p.received() > 40) return true;
            if (!(mc.level.getEntity(shot.subjectId()) instanceof HerobrineMob actor)
                    || !actor.getUUID().equals(shot.subjectUuid()) || !actor.isElitePhaseTransition()) return false;
            var stage = new EliteSpiritStage(actor);
            boolean automatic = HerobrineVesselsClientConfig.ELITE_HEROBRINE_SECOND_FORM.get()
                    && actor.elitePhaseElapsed() <= 10 && mc.screen == null && mc.player.hurtTime == 0;
            if (CinematicCameraController.offer(shot, false, stage, automatic)
                    || CinematicCameraController.offer(shot, false, stage, false)) {
                stages.put(entry.getKey(), stage); return true;
            }
            stage.close(); return false;
        });
    }

    @SubscribeEvent public static void fade(net.minecraftforge.client.event.RenderGuiEvent.Pre event) {
        if (!CinematicCameraController.active()) stages.values().forEach(stage -> stage.renderDismissed(event.getGuiGraphics()));
    }
    private static void clear() {
        ElitePhaseAudio.clear();
        stages.values().forEach(EliteSpiritStage::close); stages.clear(); pending.clear();
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { clear(); }
}
