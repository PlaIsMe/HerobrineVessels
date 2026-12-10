package com.pla.herobrine_vessels.network;

import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.client.RealmCinematic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record ClientboundRealmCinematic(ClientboundCinematicCamera shot, int kind) {
    public static final int POSSESSION = 3;
    public static final int GOD_DEATH = 4;
    public static final int GOD_ARRIVE = 5;
    public static final int INVASION = 6;
    public static final int INVASION_LEAVE = 7;
    public static final int ELITE_SECOND_FORM = 8;
    public static final int WARDEN_EAT = 9;

    public static void encode(ClientboundRealmCinematic message, FriendlyByteBuf buffer) { ClientboundCinematicCamera.encode(message.shot, buffer); buffer.writeByte(message.kind); }
    public static ClientboundRealmCinematic decode(FriendlyByteBuf buffer) { return new ClientboundRealmCinematic(ClientboundCinematicCamera.decode(buffer), buffer.readUnsignedByte()); }
    public static void handle(ClientboundRealmCinematic message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> RealmCinematic.queue(message)));
        context.get().setPacketHandled(true);
    }
}
