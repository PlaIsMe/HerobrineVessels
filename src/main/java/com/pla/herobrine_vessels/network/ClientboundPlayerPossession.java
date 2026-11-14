package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.engine.PlayerPossessionClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record ClientboundPlayerPossession(int vesselId) {
    public static void encode(ClientboundPlayerPossession message,FriendlyByteBuf buffer) { buffer.writeVarInt(message.vesselId); }
    public static ClientboundPlayerPossession decode(FriendlyByteBuf buffer) { return new ClientboundPlayerPossession(buffer.readVarInt()); }
    public static void handle(ClientboundPlayerPossession message,Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context=supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,() -> () -> PlayerPossessionClient.setVessel(message.vesselId)));
        context.setPacketHandled(true);
    }
}
