package com.pla.herobrine_vessels.mixin;

import com.pla.herobrine_vessels.world.VoidMobCut;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep the short cut anchor authoritative while allowing the victim to look around. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class VoidCutPlayerMovementMixin {
    @Shadow public ServerPlayer player;
    @Shadow private boolean clientIsFloating;
    @Shadow public abstract void resetPosition();

    @Inject(method = "handleMovePlayer", at = @At("HEAD"), cancellable = true)
    private void holdCutMovement(ServerboundMovePlayerPacket packet, CallbackInfo ci) {
        PacketUtils.ensureRunningOnSameThread(packet, (ServerGamePacketListenerImpl) (Object) this, player.serverLevel());
        if (!VoidMobCut.isAnchored(player)) return;
        float yaw = packet.getYRot(player.getYRot()), pitch = packet.getXRot(player.getXRot());
        // Leave malformed input to vanilla's validation path.
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch)
                || !Double.isFinite(packet.getX(0)) || !Double.isFinite(packet.getY(0)) || !Double.isFinite(packet.getZ(0))) return;
        player.setYRot(Mth.wrapDegrees(yaw));
        player.setXRot(Mth.clamp(pitch, -90, 90));
        clientIsFloating = false;
        resetPosition();
        ci.cancel();
    }
}
