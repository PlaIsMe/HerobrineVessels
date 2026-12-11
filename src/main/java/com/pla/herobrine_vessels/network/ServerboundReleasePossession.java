package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.world.PlayerPossession;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Empty request: clients never choose another player's UUID or vessel. */
public record ServerboundReleasePossession() implements CustomPacketPayload {

    public static final Type<ServerboundReleasePossession> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "serverbound_release_possession"));
    public static final StreamCodec<FriendlyByteBuf, ServerboundReleasePossession> STREAM_CODEC = StreamCodec.ofMember(ServerboundReleasePossession::encode, ServerboundReleasePossession::decode);

    @Override
    public Type<ServerboundReleasePossession> type() {
        return TYPE;
    }

    public static void encode(ServerboundReleasePossession message,FriendlyByteBuf buffer) {}
    public static ServerboundReleasePossession decode(FriendlyByteBuf buffer) { return new ServerboundReleasePossession(); }
    public static void handle(ServerboundReleasePossession message,IPayloadContext supplier) {
        IPayloadContext context=supplier;
        context.enqueueWork(() -> { if(((ServerPlayer) context.player())!=null) PlayerPossession.requestRelease(((ServerPlayer) context.player())); });
    }
}
