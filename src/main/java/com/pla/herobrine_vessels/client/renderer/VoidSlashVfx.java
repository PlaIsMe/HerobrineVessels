package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.VoidSlashEntity;
import com.pla.herobrine_vessels.entity.VoidSlashTerrainEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;

/** Native surfaces keep shaderpack lighting; void caps and pressure light use the depth-preserving post-world pass. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class VoidSlashVfx {
    private static final Set<Entity> EFFECTS = Collections.newSetFromMap(new WeakHashMap<>());
    private static ClientLevel currentLevel;
    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediateWithBuffers(Map.of(
            VoidRenderTypes.CUT, new BufferBuilder(32768), VoidRenderTypes.SLASH, new BufferBuilder(4096),
            VoidRenderTypes.GLOW, new BufferBuilder(4096)), new BufferBuilder(256));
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
        float partial = event.getPartialTick();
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
