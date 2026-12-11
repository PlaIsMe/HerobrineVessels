package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.engine.ClientPacketHandlers;
import com.pla.annoyinglib.specialanimation.SpecialAnimationId;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundObsidianArmorAnimation(int entityId, SpecialAnimationId animationId, int durationTicks) implements CustomPacketPayload {

    public static final Type<ClientboundObsidianArmorAnimation> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("herobrine_vessels", "clientbound_obsidian_armor_animation"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundObsidianArmorAnimation> STREAM_CODEC = StreamCodec.ofMember(ClientboundObsidianArmorAnimation::encode, ClientboundObsidianArmorAnimation::decode);

    @Override
    public Type<ClientboundObsidianArmorAnimation> type() {
        return TYPE;
    }

    public static void encode(ClientboundObsidianArmorAnimation msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId());
        buf.writeVarInt(msg.animationId().networkId());
        buf.writeVarInt(msg.durationTicks());
    }

    public static ClientboundObsidianArmorAnimation decode(FriendlyByteBuf buf) {
        return new ClientboundObsidianArmorAnimation(buf.readVarInt(), SpecialAnimationId.fromNetworkId(buf.readVarInt()), buf.readVarInt());
    }

    public static void handle(ClientboundObsidianArmorAnimation msg, IPayloadContext ctx) {
        IPayloadContext context = ctx;
        context.enqueueWork(() -> ClientPacketHandlers.handleObsidianArmorAnimation(msg));
    }
}
