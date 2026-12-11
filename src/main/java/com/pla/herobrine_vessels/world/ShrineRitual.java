package com.pla.herobrine_vessels.world;

import com.pla.annoyinglib.util.ItemStackData;

import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.annoyinglib.world.WorldEventQueue;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.network.ClientboundShrineCinematic;
import com.pla.herobrine_vessels.util.HerobrineSpeech;
import com.pla.herobrine_vessels.util.ShrineIntro;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.UUID;

/** Ritual-only camera cue followed by the lightning and summon together. */
public final class ShrineRitual implements WorldEventQueue.Handler {
    private static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "shrine_ritual");
    private static final int CAMERA_LEAD_TICKS = 4;
    private static final int CLONE_CONTROL_LEAD_TICKS = 14;

    private ShrineRitual() {}

    public static void register() {
        WorldEventQueue.register(TYPE, new ShrineRitual());
    }

    static boolean queue(ServerPlayer player, UUID id, BlockPos top, InteractionHand hand, ItemEntity offering) {
        ServerLevel level = player.serverLevel();
        CompoundTag data = new CompoundTag();
        data.putLong("Top", top.asLong());
        data.putUUID("Player", player.getUUID());
        data.putBoolean("Offhand", hand == InteractionHand.OFF_HAND);
        data.put("Tool", player.getItemInHand(hand).saveOptional(player.registryAccess()));
        if (offering != null) data.putUUID("Offering", offering.getUUID());
        Vec3 focus = Vec3.atBottomCenterOf(top.above()).add(0, 1.1, 0);
        float playerSide = (float) Math.toDegrees(Math.atan2(-(player.getX() - focus.x), player.getZ() - focus.z));
        // Offset the shot from the activator so the viewer sees the shrine and the summoned face.
        data.putFloat("CameraYaw", Mth.wrapDegrees(playerSide + 40));

        ListTag viewers = new ListTag();
        viewers.add(NbtUtils.createUUID(player.getUUID()));
        if (offering != null) {
            for (ServerPlayer viewer : level.players()) {
                if (viewer != player && viewer.isAlive() && !viewer.isSpectator() && viewer.distanceToSqr(focus) <= 30 * 30) {
                    viewers.add(NbtUtils.createUUID(viewer.getUUID()));
                }
            }
        }
        data.put("Viewers", viewers);
        if (!WorldEventQueue.get(level).schedule(level, TYPE, id, CAMERA_LEAD_TICKS, data)) return false;
        int sceneTicks = CAMERA_LEAD_TICKS + ShrineIntro.duration()
                + (offering == null ? -CLONE_CONTROL_LEAD_TICKS : HerobrineSpeech.INTRO_TICKS - HerobrineSpeech.ASCENT_TICKS + 24);
        sendShot(level, id, data, sceneTicks);
        return true;
    }

    @Override
    public boolean pre(ServerLevel level, WorldEventQueue.Entry event, long remaining) {
        return true;
    }

    @Override
    public void start(ServerLevel level, WorldEventQueue.Entry event) {
        reveal(level, event, true);
    }

    @Override
    public void end(ServerLevel level, WorldEventQueue.Entry event) {
        // An older save can still have a pending reveal from the previous lightning sequence.
        if (event.data().getBoolean("BoltFinished")) reveal(level, event, false);
        else cancelled(level, event);
    }

    private void reveal(ServerLevel level, WorldEventQueue.Entry event, boolean strike) {
        CompoundTag data = event.data();
        UUID id = event.id();
        BlockPos top = BlockPos.of(data.getLong("Top"));
        Vec3 center = Vec3.atBottomCenterOf(top.above());
        boolean resurrection = data.hasUUID("Offering");
        RealmProgression progression = RealmProgression.get(level.getServer());
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(data.getUUID("Player"));
        if (player == null || player.serverLevel() != level || !player.isAlive() || player.isSpectator()
                || player.distanceToSqr(center) > 64 || !level.hasChunkAt(top)
                || !progression.canRevealShrine(id, level, resurrection)) {
            cancelled(level, event);
            return;
        }

        InteractionHand hand = data.getBoolean("Offhand") ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack tool = player.getItemInHand(hand);
        ItemEntity offering = resurrection && level.getEntity(data.getUUID("Offering")) instanceof ItemEntity item ? item : null;
        if (!ItemStack.matches(tool, ItemStackData.parseSaved(level.registryAccess(), data.getCompound("Tool"))) || !RealmProgression.validShrine(level, top)
                || !level.mayInteract(player, top) || !level.mayInteract(player, top.above())
                || !player.mayUseItemAt(top.above(), Direction.UP, tool)
                || resurrection && (offering == null || !RealmProgression.isShrineOffering(offering, top))) {
            cancelled(level, event);
            return;
        }

        if (strike) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt == null) {
                cancelled(level, event);
                return;
            }
            bolt.moveTo(center);
            bolt.setVisualOnly(true);
            if (!level.addFreshEntity(bolt)) {
                cancelled(level, event);
                return;
            }
        }
        if (progression.revealShrine(id, player, hand, top.above(), data.getFloat("CameraYaw"), offering)) {
            progression.releaseShrine(id);
        } else {
            cancelled(level, event);
        }
    }

    @Override
    public void cancelled(ServerLevel level, WorldEventQueue.Entry event) {
        RealmProgression.get(level.getServer()).releaseShrine(event.id());
        sendShot(level, event.id(), event.data(), 0);
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(event.data().getUUID("Player"));
        if (player != null) player.displayClientMessage(RealmProgression.text("ritual_interrupted"), true);
    }

    private static void sendShot(ServerLevel level, UUID id, CompoundTag data, int ticks) {
        Vec3 focus = Vec3.atBottomCenterOf(BlockPos.of(data.getLong("Top")).above()).add(0, 1.1, 0);
        var shot = new ClientboundCinematicCamera(level.dimension().location(), -1, id, focus,
                data.getFloat("CameraYaw"), ticks, 0, true);
        for (Tag viewer : data.getList("Viewers", Tag.TAG_INT_ARRAY)) {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(NbtUtils.loadUUID(viewer));
            if (player != null) PacketDistributor.sendToPlayer(player, new ClientboundShrineCinematic(shot));
        }
    }
}
