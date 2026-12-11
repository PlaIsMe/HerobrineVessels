package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.engine.HerobrineTransformationClient;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record ClientboundHerobrineTransformation(int sourceId, UUID sourceUuid, int targetId, UUID targetUuid,
                                                int durationTicks, CompoundTag identity) implements CustomPacketPayload {

    public static final Type<ClientboundHerobrineTransformation> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_herobrine_transformation"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundHerobrineTransformation> STREAM_CODEC = StreamCodec.ofMember(ClientboundHerobrineTransformation::encode, ClientboundHerobrineTransformation::decode);

    @Override
    public Type<ClientboundHerobrineTransformation> type() {
        return TYPE;
    }

    public static void encode(ClientboundHerobrineTransformation message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.sourceId);
        buffer.writeUUID(message.sourceUuid);
        buffer.writeVarInt(message.targetId);
        buffer.writeUUID(message.targetUuid);
        buffer.writeVarInt(message.durationTicks);
        buffer.writeNbt(message.identity);
    }

    public static ClientboundHerobrineTransformation decode(FriendlyByteBuf buffer) {
        int source = buffer.readVarInt();
        UUID sourceUuid = buffer.readUUID();
        int target = buffer.readVarInt();
        UUID uuid = buffer.readUUID();
        int duration = Math.max(1, Math.min(100, buffer.readVarInt()));
        CompoundTag identity = buffer.readNbt();
        return new ClientboundHerobrineTransformation(source, sourceUuid, target, uuid, duration, identity == null ? new CompoundTag() : identity);
    }

    public static void handle(ClientboundHerobrineTransformation message, IPayloadContext supplier) {
        IPayloadContext context = supplier;
        context.enqueueWork(() -> HerobrineTransformationClient.begin(message));
    }
}
