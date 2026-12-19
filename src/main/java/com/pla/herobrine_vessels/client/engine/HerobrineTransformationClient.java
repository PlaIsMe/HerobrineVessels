package com.pla.herobrine_vessels.client.engine;

import net.neoforged.neoforge.common.util.TriState;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.renderer.VoidMobCutRenderer;
import com.pla.herobrine_vessels.network.ClientboundHerobrineTransformation;
import com.pla.herobrine_vessels.util.HerobrineTransformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.bus.api.SubscribeEvent;
import org.joml.Vector3f;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Keeps only renderer references to outgoing entities, never adds an entity or changes a server animation. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class HerobrineTransformationClient {
    private static final Map<UUID, Transition> TRANSITIONS = new LinkedHashMap<>();
    private static ClientLevel level;
    private static boolean rendering;
    private static boolean renderingSource;

    private static final class Transition {
        private final ClientboundHerobrineTransformation packet;
        @Nullable private final LivingEntity source;
        private final long received;
        private final float sourceBodyYaw;
        private LivingEntity target;
        private long started = -1;

        private Transition(ClientboundHerobrineTransformation packet, @Nullable LivingEntity source, long received) {
            this.packet = packet;
            this.source = source;
            this.received = received;
            this.sourceBodyYaw = source == null ? 0.0F : source.yBodyRot;
        }

        private float progress(float partialTick) {
            float linear = Mth.clamp((level.getGameTime() - started + partialTick) / packet.durationTicks(), 0.0F, 1.0F);
            return linear * linear * (3.0F - 2.0F * linear);
        }
    }

    private HerobrineTransformationClient() {}

    public static boolean isTransforming(UUID vessel) {
        return TRANSITIONS.containsKey(vessel);
    }

    public static void begin(ClientboundHerobrineTransformation packet) {
        ClientLevel current = Minecraft.getInstance().level;
        if (current == null) return;
        if (level != current) clear();
        level = current;
        VoidMobCutRenderer.forget(packet.sourceUuid());
        VoidMobCutRenderer.forget(packet.targetUuid());
        Entity outgoing = current.getEntity(packet.sourceId());
        LivingEntity source = outgoing instanceof LivingEntity living && outgoing.getUUID().equals(packet.sourceUuid()) ? living : null;
        if (source instanceof AbstractClientPlayer player) {
            // Spectator mode hides the live player's body. Retain a renderer-only snapshot
            // for the crossfade while the server keeps the real player safe and mounted.
            RemotePlayer snapshot = new RemotePlayer(current,player.getGameProfile()) {
                @Override public boolean isSpectator() { return false; }
            };
            snapshot.copyPosition(player);
            snapshot.yBodyRot=snapshot.yBodyRotO=player.yBodyRot;
            snapshot.yHeadRot=snapshot.yHeadRotO=player.yHeadRot;
            for(EquipmentSlot slot:EquipmentSlot.values()) snapshot.setItemSlot(slot,player.getItemBySlot(slot).copy());
            source=snapshot;
        }
        // Bound memory even if many NPCs transform simultaneously in a crowd.
        if (TRANSITIONS.size() >= 64) TRANSITIONS.remove(TRANSITIONS.keySet().iterator().next());
        TRANSITIONS.put(packet.targetUuid(), new Transition(packet, source, current.getGameTime()));
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {

        ClientLevel current = Minecraft.getInstance().level;
        if (current != level) { clear(); return; }
        if (current == null) return;
        Iterator<Transition> iterator = TRANSITIONS.values().iterator();
        while (iterator.hasNext()) {
            Transition transition = iterator.next();
            if (transition.target == null) {
                Entity arriving = current.getEntity(transition.packet.targetId());
                if (arriving instanceof LivingEntity target && arriving.getUUID().equals(transition.packet.targetUuid())) {
                    resolveTarget(transition, target);
                    if (transition.source == null) iterator.remove();
                } else if (current.getGameTime() - transition.received > 80) {
                    iterator.remove();
                }
                continue;
            }
            if (transition.target.isRemoved() || current.getGameTime() - transition.started >= transition.packet.durationTicks()) {
                iterator.remove();
                continue;
            }
            if ((current.getGameTime() - transition.started) % 2 == 0) {
                float progress = transition.progress(0.0F);
                double angle = progress * Math.PI * 5.0D;
                LivingEntity target = transition.target;
                float shade = 0.5F + 0.5F * (float) Math.sin(progress * Math.PI);
                current.addParticle(new DustParticleOptions(new Vector3f(0.32F * shade, 0.035F, 0.45F * shade), 0.65F),
                        target.getX() + Math.cos(angle) * 0.33D, target.getY() + 0.25D + progress * 1.45D,
                        target.getZ() + Math.sin(angle) * 0.33D, 0.0D, 0.025D, 0.0D);
            }
        }
    }

    @SubscribeEvent
    public static void onRender(RenderLivingEvent.Pre<?, ?> event) {
        if (rendering || level == null) return;
        Transition transition = TRANSITIONS.get(event.getEntity().getUUID());
        if (transition != null && transition.target == null) resolveTarget(transition, event.getEntity());
        if (transition != null && transition.source == null) {
            TRANSITIONS.remove(event.getEntity().getUUID());
            return;
        }
        if (transition != null && transition.target != null) {
            event.setCanceled(true);
            float progress = transition.progress(event.getPartialTick());
            float pulse = (float) Math.sin(progress * Math.PI);
            rendering = true;
            try {
                renderSource(transition, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(),
                        event.getPartialTick(), 1.0F - progress, pulse, progress);
                try (var fade = new TransformationBufferSource(event.getMultiBufferSource(), progress, pulse * 0.55F)) {
                    renderEntity(transition.target, event.getPoseStack(), fade, event.getPackedLight(), event.getPartialTick());
                }
            } finally {
                rendering = false;
                renderingSource = false;
            }
            return;
        }
        for (Transition candidate : TRANSITIONS.values()) {
            if (candidate.source == event.getEntity() && candidate.target != null) {
                event.setCanceled(true);
                return;
            }
        }
    }

    /** Covers the short source-removal / destination-spawn network gap without keeping a gameplay entity alive. */
    @SubscribeEvent
    public static void onWorldRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || level == null || rendering) return;
        Minecraft minecraft = Minecraft.getInstance();
        for (Transition transition : TRANSITIONS.values()) {
            if (transition.source == null || transition.target != null || !transition.source.isRemoved() && !transition.source.isInvisible()) continue;
            Vec3 camera = event.getCamera().getPosition();
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(transition.source.getX() - camera.x, transition.source.getY() - camera.y, transition.source.getZ() - camera.z);
            rendering = true;
            try {
                renderSource(transition, pose, minecraft.renderBuffers().bufferSource(),
                        minecraft.getEntityRenderDispatcher().getPackedLightCoords(transition.source, event.getPartialTick().getGameTimeDeltaPartialTick(false)),
                        event.getPartialTick().getGameTimeDeltaPartialTick(false), 1.0F, 0.0F, 0.0F);
            } finally {
                pose.popPose();
                rendering = false;
                renderingSource = false;
            }
        }
    }

    private static void renderSource(Transition transition, PoseStack pose, MultiBufferSource buffer, int light,
                                     float partialTick, float alpha, float pulse, float progress) {
        if (alpha <= 0.0F || transition.source == null) return;
        LivingEntity source = transition.source;
        boolean invisible = source.isInvisible();
        int deathTime = source.deathTime;
        int hurtTime = source.hurtTime;
        float bodyYaw = source.yBodyRot;
        float previousBodyYaw = source.yBodyRotO;
        float health = source.getHealth();
        renderingSource = true;
        try {
            source.setInvisible(false);
            source.deathTime = 0;
            source.hurtTime = 0;
            if (health <= 0.0F) source.setHealth(1.0F);
            source.yBodyRot = source.yBodyRotO = transition.target == null ? transition.sourceBodyYaw
                    : Mth.rotLerp(progress, transition.sourceBodyYaw, transition.target.yBodyRot);
            try (var fade = new TransformationBufferSource(buffer, alpha, pulse)) {
                renderEntity(source, pose, fade, light, partialTick);
            }
        } finally {
            source.setInvisible(invisible);
            source.deathTime = deathTime;
            source.hurtTime = hurtTime;
            source.yBodyRot = bodyYaw;
            source.yBodyRotO = previousBodyYaw;
            source.setHealth(health);
            renderingSource = false;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void renderEntity(LivingEntity entity, PoseStack pose, MultiBufferSource buffer, int light, float partialTick) {
        EntityRenderer renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
        renderer.render(entity, Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()), partialTick, pose, buffer, light);
    }

    @SubscribeEvent
    public static void onName(RenderNameTagEvent event) {
        if (renderingSource) event.setCanRender(TriState.FALSE);
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) { clear(); }

    private static void resolveTarget(Transition transition, LivingEntity target) {
        transition.target = target;
        transition.started = level.getGameTime();
        HerobrineTransformation.restoreIdentity(target, transition.packet.identity());
    }

    private static void clear() {
        TRANSITIONS.clear();
        level = null;
        rendering = false;
        renderingSource = false;
    }
}
