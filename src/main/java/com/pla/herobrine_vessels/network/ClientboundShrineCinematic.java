package com.pla.herobrine_vessels.network;

import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.client.ShrineCinematic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/** Opens or cancels the shrine shot associated with a ritual's subject UUID. */
public record ClientboundShrineCinematic(ClientboundCinematicCamera shot) {
    public static void encode(ClientboundShrineCinematic message, FriendlyByteBuf buffer) {
        ClientboundCinematicCamera.encode(message.shot, buffer);
    }
    public static ClientboundShrineCinematic decode(FriendlyByteBuf buffer) {
        return new ClientboundShrineCinematic(ClientboundCinematicCamera.decode(buffer));
    }
    public static void handle(ClientboundShrineCinematic message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ShrineCinematic.handle(message.shot)));
        context.get().setPacketHandled(true);
    }
}
