package com.pla.herobrine_vessels.network;

import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.config.HerobrineVesselsClientConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;


/** The saved-point teleport's departure/arrival shots, sent only to transported players. */
public record ClientboundTransporterCinematic(ClientboundCinematicCamera shot, boolean arrival) implements CustomPacketPayload {

    public static final Type<ClientboundTransporterCinematic> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_transporter_cinematic"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundTransporterCinematic> STREAM_CODEC = StreamCodec.ofMember(ClientboundTransporterCinematic::encode, ClientboundTransporterCinematic::decode);

    @Override
    public Type<ClientboundTransporterCinematic> type() {
        return TYPE;
    }

    public static void encode(ClientboundTransporterCinematic message, FriendlyByteBuf buffer) {
        ClientboundCinematicCamera.encode(message.shot, buffer);
        buffer.writeBoolean(message.arrival);
    }

    public static ClientboundTransporterCinematic decode(FriendlyByteBuf buffer) {
        return new ClientboundTransporterCinematic(ClientboundCinematicCamera.decode(buffer), buffer.readBoolean());
    }

    public static void handle(ClientboundTransporterCinematic message, IPayloadContext context) {
        context.enqueueWork(() -> {
                    if (HerobrineVesselsClientConfig.TRANSPORTER_TELEPORT.get())
                        CinematicCameraController.startTeleport(message.shot, message.arrival);
                    else CinematicCameraController.cancelForSubject(message.shot.subjectUuid());
                });
    }
}
