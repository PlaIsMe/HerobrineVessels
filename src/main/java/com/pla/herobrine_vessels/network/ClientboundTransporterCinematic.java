package com.pla.herobrine_vessels.network;

import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.config.HerobrineVesselsClientConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The saved-point teleport's departure/arrival shots, sent only to transported players. */
public record ClientboundTransporterCinematic(ClientboundCinematicCamera shot, boolean arrival) {
    public static void encode(ClientboundTransporterCinematic message, FriendlyByteBuf buffer) {
        ClientboundCinematicCamera.encode(message.shot, buffer);
        buffer.writeBoolean(message.arrival);
    }

    public static ClientboundTransporterCinematic decode(FriendlyByteBuf buffer) {
        return new ClientboundTransporterCinematic(ClientboundCinematicCamera.decode(buffer), buffer.readBoolean());
    }

    public static void handle(ClientboundTransporterCinematic message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> {
                    if (HerobrineVesselsClientConfig.TRANSPORTER_TELEPORT.get())
                        CinematicCameraController.startTeleport(message.shot, message.arrival);
                    else CinematicCameraController.cancelForSubject(message.shot.subjectUuid());
                }));
        context.get().setPacketHandled(true);
    }
}
