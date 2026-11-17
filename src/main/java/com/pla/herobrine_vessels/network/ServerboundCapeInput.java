package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.world.HerobrineCape;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record ServerboundCapeInput(int action) {
    public static void encode(ServerboundCapeInput msg, FriendlyByteBuf buf) { buf.writeByte(msg.action); }
    public static ServerboundCapeInput decode(FriendlyByteBuf buf) { return new ServerboundCapeInput(buf.readUnsignedByte()); }
    public static void handle(ServerboundCapeInput msg, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> { if (context.getSender() != null) HerobrineCape.input(context.getSender(), msg.action); });
        context.setPacketHandled(true);
    }
}
