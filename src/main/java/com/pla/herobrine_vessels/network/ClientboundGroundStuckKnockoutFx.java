package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.engine.GroundStuckKnockoutClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundGroundStuckKnockoutFx(int entityId, int ticks) implements CustomPacketPayload {

    public static final Type<ClientboundGroundStuckKnockoutFx> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_ground_stuck_knockout_fx"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundGroundStuckKnockoutFx> STREAM_CODEC = StreamCodec.ofMember(ClientboundGroundStuckKnockoutFx::encode, ClientboundGroundStuckKnockoutFx::decode);

    @Override
    public Type<ClientboundGroundStuckKnockoutFx> type() {
        return TYPE;
    }

    public static void encode(ClientboundGroundStuckKnockoutFx msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.entityId); buf.writeVarInt(msg.ticks); }
    public static ClientboundGroundStuckKnockoutFx decode(FriendlyByteBuf buf) { return new ClientboundGroundStuckKnockoutFx(buf.readVarInt(), buf.readVarInt()); }
    public static void handle(ClientboundGroundStuckKnockoutFx msg, IPayloadContext ctx) {
        IPayloadContext context = ctx;
        context.enqueueWork(() -> {
            GroundStuckKnockoutClient.set(msg.entityId(), msg.ticks());
        });
    }
}
