package com.pla.herobrine_vessels.network;

import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.client.ShrineCinematic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Opens or cancels the shrine shot associated with a ritual's subject UUID. */
public record ClientboundShrineCinematic(ClientboundCinematicCamera shot) implements CustomPacketPayload {

    public static final Type<ClientboundShrineCinematic> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_shrine_cinematic"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundShrineCinematic> STREAM_CODEC = StreamCodec.ofMember(ClientboundShrineCinematic::encode, ClientboundShrineCinematic::decode);

    @Override
    public Type<ClientboundShrineCinematic> type() {
        return TYPE;
    }

    public static void encode(ClientboundShrineCinematic message, FriendlyByteBuf buffer) {
        ClientboundCinematicCamera.encode(message.shot, buffer);
    }
    public static ClientboundShrineCinematic decode(FriendlyByteBuf buffer) {
        return new ClientboundShrineCinematic(ClientboundCinematicCamera.decode(buffer));
    }
    public static void handle(ClientboundShrineCinematic message, IPayloadContext context) {
        context.enqueueWork(() -> ShrineCinematic.handle(message.shot));
    }
}
