package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.engine.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundHerobrineAssistanceFx(Vec3 from) implements CustomPacketPayload {

    public static final Type<ClientboundHerobrineAssistanceFx> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_herobrine_assistance_fx"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundHerobrineAssistanceFx> STREAM_CODEC = StreamCodec.ofMember(ClientboundHerobrineAssistanceFx::encode, ClientboundHerobrineAssistanceFx::decode);

    @Override
    public Type<ClientboundHerobrineAssistanceFx> type() {
        return TYPE;
    }


    public static void encode(ClientboundHerobrineAssistanceFx msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.from.x);
        buf.writeDouble(msg.from.y);
        buf.writeDouble(msg.from.z);
    }

    public static ClientboundHerobrineAssistanceFx decode(FriendlyByteBuf buf) {
        Vec3 f = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        return new ClientboundHerobrineAssistanceFx(f);
    }

    public static void handle(ClientboundHerobrineAssistanceFx msg, IPayloadContext ctx) {
        IPayloadContext c = ctx;
        c.enqueueWork(() -> {
            ClientPacketHandlers.handleHerobrineAssistanceFx(msg);
        });
    }
}
