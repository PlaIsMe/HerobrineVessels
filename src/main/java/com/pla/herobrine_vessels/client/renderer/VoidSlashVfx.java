package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.VoidSlashEntity;
import com.pla.herobrine_vessels.entity.VoidSlashTerrainEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.ArrayList;
import java.util.Comparator;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Set;
import java.util.Collections;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/** Native surfaces keep shaderpack lighting; void caps and pressure light use the depth-preserving post-world pass. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class VoidSlashVfx {
    private static final Set<Entity> EFFECTS = Collections.newSetFromMap(new WeakHashMap<>());
    private static ClientLevel currentLevel;
    private static final MultiBufferSource.BufferSource BUFFERS = createBuffers();

    private static MultiBufferSource.BufferSource createBuffers() {
        var layers = new Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder>();
        for (var type : new RenderType[]{VoidRenderTypes.CUT, VoidRenderTypes.SLASH, VoidRenderTypes.GLOW}) {
            layers.put(type, new ByteBufferBuilder(type.bufferSize()));
        }
        return MultiBufferSource.immediateWithBuffers(layers, new ByteBufferBuilder(256));
    }
    private VoidSlashVfx() {}

    @SubscribeEvent public static void joined(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ClientLevel level)
                || !(event.getEntity() instanceof VoidSlashEntity || event.getEntity() instanceof VoidSlashTerrainEntity)) return;
        if (currentLevel != level) { EFFECTS.clear(); currentLevel = level; }
        EFFECTS.add(event.getEntity());
    }
    @SubscribeEvent public static void left(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide) EFFECTS.remove(event.getEntity());
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        EFFECTS.clear(); currentLevel = null;
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (currentLevel != mc.level) { EFFECTS.clear(); currentLevel = mc.level; }
        if (EFFECTS.isEmpty() && !VoidMobCutRenderer.hasVisualCuts()) return;
        Vec3 camera = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var slashes = new ArrayList<VoidSlashEntity>();
        try (var state = new WorldVfxRenderState(); var pass = new WorldVfxPass(event)) {
            for (var entity : EFFECTS) {
                if (entity.isInvisible() || entity.distanceToSqr(camera) > 128 * 128) continue;
                if (entity instanceof VoidSlashEntity slash && event.getFrustum().isVisible(slash.getBoundingBox().inflate(5))) slashes.add(slash);
                if (entity instanceof VoidSlashTerrainEntity terrain && event.getFrustum().isVisible(terrain.getBoundingBoxForCulling())
                        && mc.getEntityRenderDispatcher().getRenderer(terrain) instanceof VoidSlashTerrainRenderer renderer) {
                    pass.pose.pushPose();
                    Vec3 p = terrain.getPosition(partial).subtract(camera);
                    pass.pose.translate(p.x, p.y, p.z);
                    renderer.renderCaps(terrain, partial, pass.pose, BUFFERS);
                    pass.pose.popPose();
                }
            }
            VoidMobCutRenderer.renderCaps(partial, camera, pass.pose, BUFFERS);
            BUFFERS.endBatch(VoidRenderTypes.CUT);
            slashes.sort(Comparator.comparingDouble((VoidSlashEntity s) -> s.distanceToSqr(camera)).reversed());
            for (VoidSlashEntity slash : slashes) {
                pass.pose.pushPose();
                Vec3 p = slash.getPosition(partial).subtract(camera);
                pass.pose.translate(p.x, p.y, p.z);
                VoidSlashRenderer.drawSlash(slash, partial, pass.pose, BUFFERS);
                pass.pose.popPose();
            }
            BUFFERS.endBatch(VoidRenderTypes.SLASH);
            BUFFERS.endBatch(VoidRenderTypes.GLOW);
        }
    }
}
