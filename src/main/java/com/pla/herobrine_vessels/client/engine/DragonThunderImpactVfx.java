package com.pla.herobrine_vessels.client.engine;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import com.pla.herobrine_vessels.client.renderer.DragonThunderRenderer;
import com.pla.herobrine_vessels.client.renderer.WorldVfxPass;
import com.pla.herobrine_vessels.entity.DragonThunderEntity;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.renderer.DragonThunderRenderType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import java.util.LinkedHashMap;
import java.util.Map;

/** Bounded strike scars: refresh while struck, then fade after the discharge moves away. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class DragonThunderImpactVfx {
    private record Key(BlockPos pos, Direction face) {}
    private static final class Patch {
        Vec3 position;
        final long born;
        long touched;
        Patch(Vec3 position, long now) { this.position = position; born = touched = now; }
    }
    private static final Map<Key, Patch> PATCHES = new LinkedHashMap<>();
    private static final java.util.Set<DragonThunderEntity> BOLTS = new java.util.HashSet<>();
    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediateWithBuffers(
            thunderBuffers(), new ByteBufferBuilder(256));
    private static ClientLevel currentLevel;

    private static Object2ObjectLinkedOpenHashMap<net.minecraft.client.renderer.RenderType, ByteBufferBuilder> thunderBuffers() {
        var buffers = new Object2ObjectLinkedOpenHashMap<net.minecraft.client.renderer.RenderType, ByteBufferBuilder>();
        buffers.put(DragonThunderRenderType.BOLT, new ByteBufferBuilder(32768));
        buffers.put(DragonThunderRenderType.IMPACT, new ByteBufferBuilder(32768));
        return buffers;
    }

    @SubscribeEvent public static void join(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ClientLevel level && event.getEntity() instanceof DragonThunderEntity thunder) {
            reset(level);
            BOLTS.add(thunder);
        }
    }

    @SubscribeEvent public static void leave(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide && event.getEntity() instanceof DragonThunderEntity thunder) BOLTS.remove(thunder);
    }
    private DragonThunderImpactVfx() {}

    public static void touch(Level level, Vec3 position, Direction face) {
        if (!(level instanceof ClientLevel client) || face == null) return;
        reset(client);
        Key key = new Key(BlockPos.containing(position.subtract(Vec3.atLowerCornerOf(face.getNormal()).scale(.01))), face);
        Patch patch = PATCHES.get(key);
        if (patch == null) {
            if (PATCHES.size() >= 48) PATCHES.remove(PATCHES.keySet().iterator().next());
            PATCHES.put(key, new Patch(position, client.getGameTime()));
        } else { patch.position = position; patch.touched = client.getGameTime(); }
    }

    private static void reset(ClientLevel level) {
        if (currentLevel != level) { PATCHES.clear(); BOLTS.clear(); currentLevel = level; }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { reset(null); }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {

        reset(Minecraft.getInstance().level);
        if (currentLevel != null) PATCHES.values().removeIf(p -> currentLevel.getGameTime() - p.touched > 32);
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL
                || currentLevel != Minecraft.getInstance().level || (PATCHES.isEmpty() && BOLTS.isEmpty())) return;
        Vec3 camera = event.getCamera().getPosition();
        try (var pass = new WorldVfxPass(event)) {
            for (DragonThunderEntity thunder : BOLTS) {
                if (!thunder.isRemoved() && thunder.distanceToSqr(camera) <= 256 * 256) {
                    DragonThunderRenderer.draw(thunder, event.getPartialTick().getGameTimeDeltaPartialTick(false), pass.pose, BUFFERS, event.getCamera());
                }
            }
            if (!PATCHES.isEmpty()) drawPatches(pass.pose, camera, event.getPartialTick().getGameTimeDeltaPartialTick(false));
            BUFFERS.endBatch(DragonThunderRenderType.BOLT);
            BUFFERS.endBatch(DragonThunderRenderType.IMPACT);
        }
    }

    private static void drawPatches(PoseStack pose, Vec3 camera, float partial) {
        var out = BUFFERS.getBuffer(DragonThunderRenderType.IMPACT);
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        Matrix4f matrix = pose.last().pose();
        for (var entry : PATCHES.entrySet()) {
            Patch patch = entry.getValue();
            if (patch.position.distanceToSqr(camera) > 128 * 128) continue;
            float age = currentLevel.getGameTime() - patch.born + partial;
            float sinceTouch = currentLevel.getGameTime() - patch.touched + partial;
            float strength = Mth.clamp((age + 1) / 4F, 0, 1) * Mth.clamp(1 - sinceTouch / 32F, 0, 1);
            Vec3 normal = Vec3.atLowerCornerOf(entry.getKey().face().getNormal());
            Vec3 x = Math.abs(normal.y) > .5 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
            Vec3 z = normal.cross(x);
            Vec3 base = patch.position.add(normal.scale(.045));
            int seed = entry.getKey().pos().hashCode() & 31;
            // The patch follows the actual collision face, including walls and slopes made from blocks.
            quad(out, matrix, base, x, z, 3.4F, 3.4F, seed, 1, strength * .2F, true);
            quad(out, matrix, base.add(normal.scale(.01)), x, z, 2.4F, 2.4F, seed, 1, strength, true);
            Vec3 side = normal.cross(camera.subtract(base)).normalize();
            if (side.lengthSqr() < .001) side = x;
            for (int i = 0; i < 7; i++) {
                double angle = i * Math.PI * 2 / 7 + seed;
                double radius = i == 0 ? 0 : .35 + (i % 3) * .22;
                Vec3 foot = base.add(x.scale(Math.cos(angle) * radius)).add(z.scale(Math.sin(angle) * radius));
                float height = (.9F + .55F * Mth.sin(age * .3F + i * 1.7F) + (i == 0 ? .7F : 0)) * (.5F + .5F * strength);
                quad(out, matrix, foot, side, normal, .65F, height, seed + i, 0, strength * .9F, false);
            }
            for (int i = 0; i < 12; i++) {
                float life = (age * .07F + i / 12F) % 1;
                double angle = i * 2.39996 + seed;
                Vec3 spark = base.add(normal.scale(life * 2.4)).add(x.scale(Math.cos(angle) * (.3 + life))).add(z.scale(Math.sin(angle) * (.3 + life)));
                float size = .055F + .045F * (1 - life);
                quad(out, matrix, spark, side, normal, size, size * 1.7F, seed + i, 2, strength * (1 - life), true);
            }
        }
        pose.popPose();
    }

    public static void mouth(PoseStack pose, MultiBufferSource buffers, Vec3 pos, float age, Quaternionf camera) {
        if (age < 3) return;
        float charge = Mth.clamp((age - 3) / 47F, 0, 1);
        float size = .25F + charge * .8F + .08F * Mth.sin(age * .9F);
        pose.pushPose();
        pose.translate(pos.x, pos.y, pos.z);
        pose.mulPose(camera);
        var out = buffers.getBuffer(DragonThunderRenderType.IMPACT);
        quad(out, pose.last().pose(), Vec3.ZERO, new Vec3(1, 0, 0), new Vec3(0, 1, 0), size * 2.5F, size * 2.5F, 0, 1, .16F, true);
        quad(out, pose.last().pose(), Vec3.ZERO, new Vec3(1, 0, 0), new Vec3(0, 1, 0), size, size, 0, 1, .9F, true);
        pose.popPose();
    }

    private static void quad(VertexConsumer out, Matrix4f pose, Vec3 origin, Vec3 right, Vec3 up,
                             float width, float height, int seed, int mode, float alpha, boolean centered) {
        Vec3 base = centered ? origin.subtract(up.scale(height * .5)) : origin;
        Vec3 left = base.subtract(right.scale(width * .5)), r = base.add(right.scale(width * .5));
        vertex(out, pose, left, seed + .001F, mode + .001F, alpha);
        vertex(out, pose, r, seed + .999F, mode + .001F, alpha);
        vertex(out, pose, r.add(up.scale(height)), seed + .999F, mode + .999F, alpha);
        vertex(out, pose, left.add(up.scale(height)), seed + .001F, mode + .999F, alpha);
    }

    private static void vertex(VertexConsumer out, Matrix4f pose, Vec3 p, float u, float v, float alpha) {
        out.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(1F, .08F, .85F, alpha).setUv(u, v);
    }
}
