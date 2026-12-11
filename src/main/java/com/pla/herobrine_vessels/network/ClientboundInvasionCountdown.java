package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.gui.HerobrineInvasionCountdown;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.UUID;

/** Positive deadline: countdown. Zero: hide. Negative: cancel this Greg's cinematic too. */
public record ClientboundInvasionCountdown(ResourceLocation dimension, UUID greg, long opensAt, boolean god) implements CustomPacketPayload {

    public static final Type<ClientboundInvasionCountdown> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_invasion_countdown"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundInvasionCountdown> STREAM_CODEC = StreamCodec.ofMember(ClientboundInvasionCountdown::encode, ClientboundInvasionCountdown::decode);

    @Override
    public Type<ClientboundInvasionCountdown> type() {
        return TYPE;
    }

    public ClientboundInvasionCountdown(ResourceLocation dimension, UUID greg, long opensAt) {
        this(dimension, greg, opensAt, false);
    }
    public static void encode(ClientboundInvasionCountdown message, FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(message.dimension); buffer.writeUUID(message.greg); buffer.writeLong(message.opensAt);
        buffer.writeBoolean(message.god);
    }
    public static ClientboundInvasionCountdown decode(FriendlyByteBuf buffer) {
        return new ClientboundInvasionCountdown(buffer.readResourceLocation(), buffer.readUUID(), buffer.readLong(), buffer.readBoolean());
    }
    public static void handle(ClientboundInvasionCountdown message, IPayloadContext supplier) {
        supplier.enqueueWork(() -> HerobrineInvasionCountdown.receive(message));
    }
}
