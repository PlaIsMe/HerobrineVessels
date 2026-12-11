package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.renderer.VoidMobCutRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import com.pla.herobrine_vessels.HerobrineVessels;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record ClientboundVoidMobCut(int entityId, UUID uuid, long start, Vec3 origin, double cutHeight, float lift, float tilt) implements CustomPacketPayload {
    public static final Type<ClientboundVoidMobCut> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "void_mob_cut"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundVoidMobCut> STREAM_CODEC =
            StreamCodec.of(ClientboundVoidMobCut::encode, ClientboundVoidMobCut::decode);

    @Override public Type<ClientboundVoidMobCut> type() { return TYPE; }


    public static void encode(FriendlyByteBuf b, ClientboundVoidMobCut p) {
        b.writeVarInt(p.entityId); b.writeUUID(p.uuid); b.writeLong(p.start);
        b.writeDouble(p.origin.x); b.writeDouble(p.origin.y); b.writeDouble(p.origin.z);
        b.writeDouble(p.cutHeight); b.writeFloat(p.lift); b.writeFloat(p.tilt);
    }
    public static ClientboundVoidMobCut decode(FriendlyByteBuf b) {
        return new ClientboundVoidMobCut(b.readVarInt(), b.readUUID(), b.readLong(),
                new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), b.readDouble(), b.readFloat(), b.readFloat());
    }
    public static void handle(ClientboundVoidMobCut packet, IPayloadContext context) {
        context.enqueueWork(() -> VoidMobCutRenderer.begin(packet));
    }
}
