package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.engine.VoidCutMesh;
import com.pla.herobrine_vessels.client.engine.VoidMobMesh;
import com.pla.herobrine_vessels.network.ClientboundVoidMobCut;
import com.pla.herobrine_vessels.util.VoidLiftMotion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Captures the target's own renderer once; skins, equipment, emissive layers and arbitrary rig proportions stay intact. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class VoidMobCutRenderer {
    private static final Map<UUID, Cut> ACTIVE = new LinkedHashMap<>();
    private static ClientLevel currentLevel;
    private static boolean capturing;
    public static boolean hasVisualCuts() { return currentLevel == Minecraft.getInstance().level && !ACTIVE.isEmpty(); }
    public static void forget(UUID uuid) { ACTIVE.remove(uuid); }
    private static final class Cut {
        final ClientboundVoidMobCut packet;
        VoidCutMesh.Mesh mesh;
        boolean failed;
        Cut(ClientboundVoidMobCut packet) { this.packet = packet; }
    }

    public static ClientboundVoidMobCut localPlayerCut() {
        var player = Minecraft.getInstance().player;
        if (player == null || currentLevel != player.level() || !player.isAlive() || player.isPassenger() || player.isSpectator()) return null;
        Cut cut = ACTIVE.get(player.getUUID());
        if (cut == null || cut.packet.entityId() != player.getId()
                || player.position().distanceToSqr(cut.packet.origin()) > 16
                || player.level().getGameTime() - cut.packet.start() >= VoidLiftMotion.DURATION) return null;
        return cut.packet;
    }

    public static void begin(ClientboundVoidMobCut packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        if (level != currentLevel) { ACTIVE.clear(); currentLevel = level; }
        if (level.getGameTime() - packet.start() >= VoidLiftMotion.DURATION) {
            return;
        }
        if (ACTIVE.size() >= 96) ACTIVE.remove(ACTIVE.keySet().iterator().next());
        ACTIVE.put(packet.uuid(), new Cut(packet));
    }

    public static boolean render(Entity entity, double x, double y, double z, float yaw, float partial,
                                 PoseStack poses, MultiBufferSource buffers, int light) {
        if (capturing || !(entity instanceof LivingEntity living) || entity.isSpectator()) return false;
        // Keep ordinary first-person arms; the separate camera offset follows the upper half.
        if (entity == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) return false;
        Cut cut = ACTIVE.get(entity.getUUID());
        if (cut == null || cut.failed || currentLevel != entity.level()) return false;
        float age = (float) (entity.level().getGameTime() - cut.packet.start()) + partial;
        if (age >= VoidLiftMotion.DURATION) return false;
        if (entity.position().distanceToSqr(cut.packet.origin()) > 16 || entity.isPassenger()) {
            ACTIVE.remove(entity.getUUID()); return false;
        }
        if (cut.mesh == null) {
            try (VoidCutMesh.Capture capture = new VoidCutMesh.Capture()) {
                capturing = true;
                var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(living);
                PoseStack local = new PoseStack();
                Vec3 offset = renderer.getRenderOffset(living, partial);
                local.translate(offset.x, offset.y - cut.packet.cutHeight(), offset.z);
                int hurt = living.hurtTime;
                living.hurtTime = 0;
                try { renderer.render(living, yaw, partial, local, capture, light); }
                finally { living.hurtTime = hurt; }
                cut.mesh = VoidMobMesh.cut(capture.finish());

                if (cut.mesh.upper().isEmpty() || cut.mesh.lower().isEmpty()) { cut.failed = true; return false; }
            } catch (RuntimeException ex) {
                cut.failed = true;
                return false;
            } finally { capturing = false; }
        }
        poses.pushPose();
        // Dispatcher x/y/z are interpolated camera-relative coordinates. Anchor against any residual packet interpolation.
        Vec3 interpolated = entity.getPosition(partial), anchor = cut.packet.origin();
        poses.translate(x + anchor.x - interpolated.x, y + anchor.y - interpolated.y + cut.packet.cutHeight(), z + anchor.z - interpolated.z);
        draw(cut, age, poses, buffers);
        poses.popPose();
        return true;
    }

    private static void draw(Cut cut, float age, PoseStack poses, MultiBufferSource buffers) {
        draw(cut, age, poses, buffers, false);
    }

    private static void draw(Cut cut, float age, PoseStack poses, MultiBufferSource buffers, boolean caps) {
        VoidCutMesh.draw(cut.mesh.lower(caps), poses.last(), buffers, caps);
        poses.pushPose();
        poses.translate(0, VoidLiftMotion.height(age, cut.packet.lift()), 0);
        poses.mulPose(new Quaternionf().rotationZ(VoidLiftMotion.roll(age, cut.packet.tilt()) * (float) Math.PI / 180));
        VoidCutMesh.draw(cut.mesh.upper(caps), poses.last(), buffers, caps);
        poses.popPose();
    }

    public static void renderCaps(float partial, Vec3 camera, PoseStack poses, MultiBufferSource buffers) {
        var mc = Minecraft.getInstance();
        if (currentLevel == null || currentLevel != mc.level) return;
        for (Cut cut : ACTIVE.values()) {
            if (cut.mesh == null || cut.failed) continue;
            Entity entity = currentLevel.getEntity(cut.packet.entityId());
            if (entity != null && (!entity.getUUID().equals(cut.packet.uuid()) || entity.isInvisible() || entity.isPassenger() || entity.isSpectator()
                    || entity.position().distanceToSqr(cut.packet.origin()) > 16)) continue;
            if (entity == mc.player && mc.options.getCameraType().isFirstPerson()) continue;
            float age = currentLevel.getGameTime() - cut.packet.start() + partial;
            if (age >= VoidLiftMotion.DURATION || cut.packet.origin().distanceToSqr(camera) > 128 * 128) continue;
            poses.pushPose();
            Vec3 p = cut.packet.origin().subtract(camera).add(0, cut.packet.cutHeight(), 0);
            poses.translate(p.x, p.y, p.z);
            draw(cut, age, poses, buffers, true);
            poses.popPose();
        }
    }

    @SubscribeEvent public static void name(RenderNameTagEvent event) { if (capturing) event.setResult(Event.Result.DENY); }

    @SubscribeEvent public static void respawn(ClientPlayerNetworkEvent.Clone event) {
        ACTIVE.remove(event.getOldPlayer().getUUID());
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ACTIVE.clear(); currentLevel = null;
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level != currentLevel) { ACTIVE.clear(); currentLevel = level; }
        if (level != null) ACTIVE.values().removeIf(c -> level.getGameTime() - c.packet.start() > VoidLiftMotion.DURATION + 1);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void holdLocalPlayer(LivingEvent.LivingTickEvent event) {
        var player = Minecraft.getInstance().player;
        if (event.getEntity() != player || player == null || !player.level().isClientSide) return;
        Cut cut = ACTIVE.get(player.getUUID());
        if (cut == null || currentLevel != player.level() || cut.packet.entityId() != player.getId()) return;
        long age = player.level().getGameTime() - cut.packet.start();
        // Client game time can trail the packet's server start by a few ticks. Keep the pending cut until that clock catches up.
        if (age >= VoidLiftMotion.DURATION || !player.isAlive() || player.isPassenger() || player.isSpectator()
                || player.position().distanceToSqr(cut.packet.origin()) > 16) {
            ACTIVE.remove(player.getUUID()); return;
        }
        player.setPos(cut.packet.origin());
        player.setDeltaMovement(Vec3.ZERO);
        player.xxa = player.yya = player.zza = 0;
        player.input.forwardImpulse = player.input.leftImpulse = 0;
        player.input.jumping = player.input.shiftKeyDown = false;
        player.setSprinting(false);
        player.baseTick();
        event.setCanceled(true);
    }

    @SubscribeEvent public static void removedBodies(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || currentLevel == null) return;
        var mc = Minecraft.getInstance();
        var buffers = mc.renderBuffers().bufferSource();
        Vec3 camera = event.getCamera().getPosition();
        for (Cut cut : ACTIVE.values()) {
            if (cut.mesh == null || cut.failed || currentLevel.getEntity(cut.packet.entityId()) != null) continue;
            float age = currentLevel.getGameTime() - cut.packet.start() + event.getPartialTick();
            if (age >= VoidLiftMotion.DURATION) continue;
            PoseStack poses = event.getPoseStack();
            poses.pushPose();
            Vec3 p = cut.packet.origin().subtract(camera).add(0, cut.packet.cutHeight(), 0);
            poses.translate(p.x, p.y, p.z);
            draw(cut, age, poses, buffers);
            poses.popPose();
        }
    }
}
