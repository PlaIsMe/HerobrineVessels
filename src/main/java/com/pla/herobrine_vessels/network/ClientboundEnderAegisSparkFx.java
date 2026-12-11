package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.engine.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundEnderAegisSparkFx(Vec3 from, Vec3 to) implements CustomPacketPayload {

    public static final Type<ClientboundEnderAegisSparkFx> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_ender_aegis_spark_fx"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundEnderAegisSparkFx> STREAM_CODEC = StreamCodec.ofMember(ClientboundEnderAegisSparkFx::encode, ClientboundEnderAegisSparkFx::decode);

    @Override
    public Type<ClientboundEnderAegisSparkFx> type() {
        return TYPE;
    }


    public static void encode(ClientboundEnderAegisSparkFx msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.from.x);
        buf.writeDouble(msg.from.y);
        buf.writeDouble(msg.from.z);
        buf.writeDouble(msg.to.x);
        buf.writeDouble(msg.to.y);
        buf.writeDouble(msg.to.z);
    }

    public static ClientboundEnderAegisSparkFx decode(FriendlyByteBuf buf) {
        Vec3 from = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        Vec3 to = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        return new ClientboundEnderAegisSparkFx(from, to);
    }

    public static void handle(ClientboundEnderAegisSparkFx msg, IPayloadContext ctx) {
        IPayloadContext c = ctx;
        c.enqueueWork(() -> ClientPacketHandlers.handleEnderAegisSparkFx(msg));
    }
}
