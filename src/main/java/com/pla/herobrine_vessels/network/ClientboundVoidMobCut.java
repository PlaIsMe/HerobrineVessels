package com.pla.herobrine_vessels.network;

import com.pla.herobrine_vessels.client.renderer.VoidMobCutRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record ClientboundVoidMobCut(int entityId, UUID uuid, long start, Vec3 origin, double cutHeight, float lift, float tilt) {
    public static void encode(ClientboundVoidMobCut p, FriendlyByteBuf b) {
        b.writeVarInt(p.entityId); b.writeUUID(p.uuid); b.writeLong(p.start);
        b.writeDouble(p.origin.x); b.writeDouble(p.origin.y); b.writeDouble(p.origin.z);
        b.writeDouble(p.cutHeight); b.writeFloat(p.lift); b.writeFloat(p.tilt);
    }
    public static ClientboundVoidMobCut decode(FriendlyByteBuf b) {
        return new ClientboundVoidMobCut(b.readVarInt(), b.readUUID(), b.readLong(),
                new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), b.readDouble(), b.readFloat(), b.readFloat());
    }
    public static void handle(ClientboundVoidMobCut p, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> VoidMobCutRenderer.begin(p)));
        context.setPacketHandled(true);
    }
}
