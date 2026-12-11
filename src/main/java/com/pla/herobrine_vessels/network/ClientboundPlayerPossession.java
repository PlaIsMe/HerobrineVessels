package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.engine.PlayerPossessionClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundPlayerPossession(int vesselId) implements CustomPacketPayload {

    public static final Type<ClientboundPlayerPossession> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_player_possession"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerPossession> STREAM_CODEC = StreamCodec.ofMember(ClientboundPlayerPossession::encode, ClientboundPlayerPossession::decode);

    @Override
    public Type<ClientboundPlayerPossession> type() {
        return TYPE;
    }

    public static void encode(ClientboundPlayerPossession message,FriendlyByteBuf buffer) { buffer.writeVarInt(message.vesselId); }
    public static ClientboundPlayerPossession decode(FriendlyByteBuf buffer) { return new ClientboundPlayerPossession(buffer.readVarInt()); }
    public static void handle(ClientboundPlayerPossession message,IPayloadContext supplier) {
        IPayloadContext context=supplier;
        context.enqueueWork(() -> PlayerPossessionClient.setVessel(message.vesselId));
    }
}
