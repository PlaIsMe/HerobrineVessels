package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.renderer.EnderEyePillarPreview;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ClientboundEnderEyePillars(int playerId, boolean cooldown) {
    public static void encode(ClientboundEnderEyePillars message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.playerId());
        buffer.writeBoolean(message.cooldown());
    }

    public static ClientboundEnderEyePillars decode(FriendlyByteBuf buffer) {
        return new ClientboundEnderEyePillars(buffer.readVarInt(), buffer.readBoolean());
    }

    public static void handle(ClientboundEnderEyePillars message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> EnderEyePillarPreview.setCooldown(message.playerId(), message.cooldown())));
        context.setPacketHandled(true);
    }
}
