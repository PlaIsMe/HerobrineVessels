package com.pla.herobrine_vessels.client.renderer;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.math.Axis;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.init.HerobrineVesselsModBlocks;
import com.pla.herobrine_vessels.init.HerobrineVesselsModItems;
import com.pla.herobrine_vessels.util.ShadowPillarFormation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class EnderEyePillarPreview {
    private static final Set<Player> ON_COOLDOWN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final ShadowPillarFormation[] SLOTS = ShadowPillarFormation.values();

    private EnderEyePillarPreview() {}

    public static void setCooldown(int playerId, boolean cooldown) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(playerId) instanceof Player player) {
            if (cooldown) ON_COOLDOWN.add(player);
            else ON_COOLDOWN.remove(player);
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        Vec3 camera = event.getCamera().getPosition();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var pose = event.getPoseStack();
        var buffers = minecraft.renderBuffers().bufferSource();
        var block = HerobrineVesselsModBlocks.SHADOW_OBSIDIAN_SHORT_PILLAR.get().defaultBlockState();

        for (Player player : minecraft.level.players()) {
            if (!player.isAlive() || player.isSpectator() || player.isInvisible() || ON_COOLDOWN.contains(player)
                    || !player.getOffhandItem().is(HerobrineVesselsModItems.HEROBRINE_ENDER_EYE.get())
                    || player.distanceToSqr(camera) > 64 * 64) continue;

            // Use the same multi-axis tumble as BlockProjectileRenderer, centered on each interpolated slot.
            float age = player.tickCount + partialTick;
            for (ShadowPillarFormation slot : SLOTS) {
                Vec3 position = slot.position(player, partialTick);
                if (!event.getFrustum().isVisible(AABB.ofSize(position, 1.5, 1.5, 1.5))) continue;
                float rate = slot.ordinal() - 1;
                pose.pushPose();
                pose.translate(position.x - camera.x, position.y - camera.y, position.z - camera.z);
                pose.mulPose(Axis.XP.rotationDegrees((3 + rate) * age % 360));
                pose.mulPose(Axis.YP.rotationDegrees((4 - rate) * age % 360));
                pose.mulPose(Axis.ZP.rotationDegrees((rate * 2 - 1) * age % 360));
                pose.translate(-0.5, -0.5, -0.5);
                int light = LevelRenderer.getLightColor(minecraft.level, BlockPos.containing(position));
                minecraft.getBlockRenderer().renderSingleBlock(block, pose, buffers, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
    }
}
