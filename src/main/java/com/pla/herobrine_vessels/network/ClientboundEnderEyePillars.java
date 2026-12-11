package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.renderer.EnderEyePillarPreview;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record ClientboundEnderEyePillars(int playerId, boolean cooldown) implements CustomPacketPayload {

    public static final Type<ClientboundEnderEyePillars> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_ender_eye_pillars"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundEnderEyePillars> STREAM_CODEC = StreamCodec.ofMember(ClientboundEnderEyePillars::encode, ClientboundEnderEyePillars::decode);

    @Override
    public Type<ClientboundEnderEyePillars> type() {
        return TYPE;
    }

    public static void encode(ClientboundEnderEyePillars message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.playerId());
        buffer.writeBoolean(message.cooldown());
    }

    public static ClientboundEnderEyePillars decode(FriendlyByteBuf buffer) {
        return new ClientboundEnderEyePillars(buffer.readVarInt(), buffer.readBoolean());
    }

    public static void handle(ClientboundEnderEyePillars message, IPayloadContext contextSupplier) {
        IPayloadContext context = contextSupplier;
        context.enqueueWork(() -> EnderEyePillarPreview.setCooldown(message.playerId(), message.cooldown()));
    }
}
