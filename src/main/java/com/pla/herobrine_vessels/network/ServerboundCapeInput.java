package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.world.HerobrineCape;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ServerboundCapeInput(int action) implements CustomPacketPayload {

    public static final Type<ServerboundCapeInput> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "serverbound_cape_input"));
    public static final StreamCodec<FriendlyByteBuf, ServerboundCapeInput> STREAM_CODEC = StreamCodec.ofMember(ServerboundCapeInput::encode, ServerboundCapeInput::decode);

    @Override
    public Type<ServerboundCapeInput> type() {
        return TYPE;
    }

    public static void encode(ServerboundCapeInput msg, FriendlyByteBuf buf) { buf.writeByte(msg.action); }
    public static ServerboundCapeInput decode(FriendlyByteBuf buf) { return new ServerboundCapeInput(buf.readUnsignedByte()); }
    public static void handle(ServerboundCapeInput msg, IPayloadContext supplier) {
        var context = supplier;
        context.enqueueWork(() -> { if (((ServerPlayer) context.player()) != null) HerobrineCape.input(((ServerPlayer) context.player()), msg.action); });
    }
}
