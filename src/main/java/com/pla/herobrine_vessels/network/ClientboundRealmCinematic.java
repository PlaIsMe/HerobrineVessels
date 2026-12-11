package com.pla.herobrine_vessels.network;

import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.client.RealmCinematic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundRealmCinematic(ClientboundCinematicCamera shot, int kind) implements CustomPacketPayload {

    public static final Type<ClientboundRealmCinematic> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_realm_cinematic"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundRealmCinematic> STREAM_CODEC = StreamCodec.ofMember(ClientboundRealmCinematic::encode, ClientboundRealmCinematic::decode);

    @Override
    public Type<ClientboundRealmCinematic> type() {
        return TYPE;
    }

    public static final int POSSESSION = 3;
    public static final int GOD_DEATH = 4;
    public static final int GOD_ARRIVE = 5;
    public static final int INVASION = 6;
    public static final int INVASION_LEAVE = 7;
    public static final int ELITE_SECOND_FORM = 8;
    public static final int WARDEN_EAT = 9;

    public static void encode(ClientboundRealmCinematic message, FriendlyByteBuf buffer) { ClientboundCinematicCamera.encode(message.shot, buffer); buffer.writeByte(message.kind); }
    public static ClientboundRealmCinematic decode(FriendlyByteBuf buffer) { return new ClientboundRealmCinematic(ClientboundCinematicCamera.decode(buffer), buffer.readUnsignedByte()); }
    public static void handle(ClientboundRealmCinematic message, IPayloadContext context) {
        context.enqueueWork(() -> RealmCinematic.queue(message));
    }
}
