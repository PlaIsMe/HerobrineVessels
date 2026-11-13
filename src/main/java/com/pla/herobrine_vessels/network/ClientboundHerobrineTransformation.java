package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.engine.HerobrineTransformationClient;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record ClientboundHerobrineTransformation(int sourceId, UUID sourceUuid, int targetId, UUID targetUuid,
                                                int durationTicks, CompoundTag identity) {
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

    public static void handle(ClientboundHerobrineTransformation message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> HerobrineTransformationClient.begin(message)));
        context.setPacketHandled(true);
    }
}
