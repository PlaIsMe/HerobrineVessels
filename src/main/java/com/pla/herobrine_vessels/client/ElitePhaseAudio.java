package com.pla.herobrine_vessels.client;

import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Non-dialogue accents follow the physical encounter, independently of camera entry/refocus. */
public final class ElitePhaseAudio {
    public static final int RELEASE_TICK = 311;
    private static final Map<UUID, Accents> playing = new HashMap<>();
    private ElitePhaseAudio() {}

    public static void tick() {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) { clear(); return; }
        for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof HerobrineMob actor) || !actor.isAlive()
                    || !actor.isElitePhaseTransition() || actor.distanceToSqr(mc.player) > 48 * 48) continue;
            var accents = playing.computeIfAbsent(actor.getUUID(), id -> new Accents(actor));
            if (!accents.releaseStarted && actor.elitePhaseElapsed() >= RELEASE_TICK) {
                accents.releaseStarted = true;
                accents.release = play(actor, HerobrineVesselsModSounds.ELITE_PHASE_RELEASE.get(), .65F);
            }
        }
        playing.values().removeIf(accents -> {
            if (!accents.actor.isAlive() || accents.actor.isRemoved() || accents.actor.level() != mc.level) {
                accents.stop(); return true;
            }
            // A normal phase completion must not truncate the release/reverb tail.
            return !accents.actor.isElitePhaseTransition()
                    && (accents.intro == null || !mc.getSoundManager().isActive(accents.intro))
                    && (accents.release == null || !mc.getSoundManager().isActive(accents.release));
        });
    }

    public static void clear() { playing.values().forEach(Accents::stop); playing.clear(); }

    private static AccentSound play(HerobrineMob actor, SoundEvent event, float volume) {
        var sound = new AccentSound(actor, event, volume);
        Minecraft.getInstance().getSoundManager().play(sound);
        return sound;
    }

    private static final class Accents {
        final HerobrineMob actor;
        AccentSound intro, release;
        boolean releaseStarted;
        Accents(HerobrineMob actor) {
            this.actor = actor;
            int elapsed = actor.elitePhaseElapsed();
            // Late tracking cannot seek an OGG: never restart an already-past accent.
            if (elapsed <= 10) intro = play(actor, HerobrineVesselsModSounds.ELITE_PHASE_GATHER.get(), .7F);
            releaseStarted = elapsed >= RELEASE_TICK;
        }
        void stop() {
            if (intro != null) Minecraft.getInstance().getSoundManager().stop(intro);
            if (release != null) Minecraft.getInstance().getSoundManager().stop(release);
        }
    }

    private static final class AccentSound extends AbstractTickableSoundInstance {
        private final HerobrineMob actor;
        AccentSound(HerobrineMob actor, SoundEvent event, float gain) {
            super(event, SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
            this.actor = actor;
            volume = gain; attenuation = Attenuation.NONE;
            x = actor.getX(); y = actor.getY(); z = actor.getZ();
        }
        @Override public void tick() {
            if (!actor.isAlive() || actor.isRemoved() || actor.level() != Minecraft.getInstance().level) stop();
            else { x = actor.getX(); y = actor.getY(); z = actor.getZ(); }
        }
    }
}
