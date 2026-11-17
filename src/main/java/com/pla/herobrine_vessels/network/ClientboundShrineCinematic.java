package com.pla.herobrine_vessels.network;

import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/** Statue framing also survives the activator becoming a possessed spectator. */
public record ClientboundShrineCinematic(ClientboundCinematicCamera shot) {
    public static void encode(ClientboundShrineCinematic message, FriendlyByteBuf buffer) {
        ClientboundCinematicCamera.encode(message.shot, buffer);
    }
    public static ClientboundShrineCinematic decode(FriendlyByteBuf buffer) {
        return new ClientboundShrineCinematic(ClientboundCinematicCamera.decode(buffer));
    }
    public static void handle(ClientboundShrineCinematic message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> CinematicCameraController.startIncludingSpectators(message.shot)));
        context.get().setPacketHandled(true);
    }
}
