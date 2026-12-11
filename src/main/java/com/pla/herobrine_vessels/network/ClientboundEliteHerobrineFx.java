package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.engine.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundEliteHerobrineFx(int entityId, int tickCount, Vec3 pos, boolean extraParticle) implements CustomPacketPayload {

    public static final Type<ClientboundEliteHerobrineFx> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_elite_herobrine_fx"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundEliteHerobrineFx> STREAM_CODEC = StreamCodec.ofMember(ClientboundEliteHerobrineFx::encode, ClientboundEliteHerobrineFx::decode);

    @Override
    public Type<ClientboundEliteHerobrineFx> type() {
        return TYPE;
    }


    public static void encode(ClientboundEliteHerobrineFx msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entityId);
        buf.writeInt(msg.tickCount);
        buf.writeDouble(msg.pos.x);
        buf.writeDouble(msg.pos.y);
        buf.writeDouble(msg.pos.z);
        buf.writeBoolean(msg.extraParticle);
    }

    public static ClientboundEliteHerobrineFx decode(FriendlyByteBuf buf) {
        int entityId = buf.readInt();
        int tickCount = buf.readInt();
        Vec3 pos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        return new ClientboundEliteHerobrineFx(entityId, tickCount, pos, buf.readBoolean());
    }

    public static void handle(ClientboundEliteHerobrineFx msg, IPayloadContext ctx) {
        IPayloadContext c = ctx;
        c.enqueueWork(() -> ClientPacketHandlers.handleEliteHerobrineFx(msg));
    }
}
