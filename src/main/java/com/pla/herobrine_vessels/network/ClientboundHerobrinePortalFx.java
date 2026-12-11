package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.engine.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundHerobrinePortalFx(Vec3 from) implements CustomPacketPayload {

    public static final Type<ClientboundHerobrinePortalFx> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_herobrine_portal_fx"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundHerobrinePortalFx> STREAM_CODEC = StreamCodec.ofMember(ClientboundHerobrinePortalFx::encode, ClientboundHerobrinePortalFx::decode);

    @Override
    public Type<ClientboundHerobrinePortalFx> type() {
        return TYPE;
    }


    public static void encode(ClientboundHerobrinePortalFx msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.from.x);
        buf.writeDouble(msg.from.y);
        buf.writeDouble(msg.from.z);
    }

    public static ClientboundHerobrinePortalFx decode(FriendlyByteBuf buf) {
        Vec3 f = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        return new ClientboundHerobrinePortalFx(f);
    }

    public static void handle(ClientboundHerobrinePortalFx msg, IPayloadContext ctx) {
        IPayloadContext c = ctx;
        c.enqueueWork(() -> {
            ClientPacketHandlers.handleHerobrinePortalFx(msg);
        });
    }
}
