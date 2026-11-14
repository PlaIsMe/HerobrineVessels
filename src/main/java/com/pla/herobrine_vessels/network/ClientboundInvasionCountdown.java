package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.gui.HerobrineInvasionCountdown;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.UUID;
import java.util.function.Supplier;

/** Positive deadline: countdown. Zero: hide. Negative: cancel this Greg's cinematic too. */
public record ClientboundInvasionCountdown(ResourceLocation dimension, UUID greg, long opensAt, boolean god) {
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
    public static void handle(ClientboundInvasionCountdown message, Supplier<NetworkEvent.Context> supplier) {
        supplier.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> HerobrineInvasionCountdown.receive(message)));
        supplier.get().setPacketHandled(true);
    }
}
