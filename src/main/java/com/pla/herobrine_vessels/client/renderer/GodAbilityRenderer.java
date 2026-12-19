package com.pla.herobrine_vessels.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.BlackHoleEntity;
import com.pla.herobrine_vessels.entity.GodHandObsidianEntity;
import com.pla.herobrine_vessels.entity.VesselColossusEntity;
import com.pla.herobrine_vessels.entity.VesselSpikeEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Set;
import java.util.WeakHashMap;

/** Draws ability models after shaderpack composition, against the world depth buffer. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public abstract class GodAbilityRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final Set<Entity> ABILITIES = Collections.newSetFromMap(new WeakHashMap<>());
    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediate(new ByteBufferBuilder(32768));
    private static ClientLevel currentLevel;

    protected GodAbilityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    protected abstract void renderAbility(T entity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light);

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ClientLevel level)) return;
        Entity entity = event.getEntity();
        if (!(entity instanceof VesselColossusEntity || entity instanceof VesselSpikeEntity
                || entity instanceof BlackHoleEntity || entity instanceof GodHandObsidianEntity)) return;
        resetLevel(level);
        ABILITIES.add(entity);
    }

    @SubscribeEvent
    public static void left(EntityLeaveLevelEvent event) {
        if (event.getLevel() == currentLevel) ABILITIES.remove(event.getEntity());
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        resetLevel(null);
    }

    private static void resetLevel(ClientLevel level) {
        if (currentLevel == level) return;
        ABILITIES.clear();
        currentLevel = level;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void renderAbilities(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        Minecraft mc = Minecraft.getInstance();
        resetLevel(mc.level);
        if (ABILITIES.isEmpty()) return;

        Vec3 camera = event.getCamera().getPosition();
        var dispatcher = mc.getEntityRenderDispatcher();
        var visible = new ArrayList<Entity>();
        for (Entity entity : ABILITIES) {
            if (!entity.isRemoved() && !entity.isInvisible()
                    && dispatcher.shouldRender(entity, event.getFrustum(), camera.x, camera.y, camera.z)) {
                visible.add(entity);
            }
        }
        if (visible.isEmpty()) return;
        visible.sort(Comparator.comparingDouble((Entity entity) -> entity.distanceToSqr(camera)).reversed());

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        // Run after the realm sky so it cannot cover the color-only black hole.
        try (var state = new WorldVfxRenderState(3); var pass = new WorldVfxPass(event)) {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            for (Entity entity : visible) {
                if (!(dispatcher.getRenderer(entity) instanceof GodAbilityRenderer<?> renderer)) continue;
                Vec3 offset = entity.getPosition(partialTick).subtract(camera);
                pass.pose.pushPose();
                try {
                    pass.pose.translate(offset.x, offset.y, offset.z);
                    renderer.drawTracked(entity, partialTick, pass.pose, dispatcher.getPackedLightCoords(entity, partialTick));
                } finally {
                    pass.pose.popPose();
                }
            }
            BUFFERS.endBatch();
        }
    }

    @SuppressWarnings("unchecked")
    private void drawTracked(Entity entity, float partialTick, PoseStack pose, int light) {
        // The dispatcher selected this renderer for the tracked entity's type.
        renderAbility((T) entity, partialTick, pose, BUFFERS, light);
    }
}
