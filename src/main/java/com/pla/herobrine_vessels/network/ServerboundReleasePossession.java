package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.world.PlayerPossession;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/** Empty request: clients never choose another player's UUID or vessel. */
public record ServerboundReleasePossession() {
    public static void encode(ServerboundReleasePossession message,FriendlyByteBuf buffer) {}
    public static ServerboundReleasePossession decode(FriendlyByteBuf buffer) { return new ServerboundReleasePossession(); }
    public static void handle(ServerboundReleasePossession message,Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context=supplier.get();
        context.enqueueWork(() -> { if(context.getSender()!=null) PlayerPossession.requestRelease(context.getSender()); });
        context.setPacketHandled(true);
    }
}
