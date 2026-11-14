package com.pla.herobrine_vessels.util;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.clazz.FakePlayer;
import com.pla.herobrine_vessels.network.ClientboundHerobrineTransformation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.PacketDistributor;

/** Visual handoff only: replacement AI, equipment, loot and spawn timing stay with their existing callers. */
public final class HerobrineTransformation {
    public static final int DURATION_TICKS = 28;
    public static final String IDENTITY_TAG = "PossessionIdentity";

    private HerobrineTransformation() {}

    /** Send before the outgoing entity is removed so its tracking clients can retain its exact renderer/skin. */
    public static void begin(LivingEntity source, LivingEntity replacement) {
        if (!(source.level() instanceof ServerLevel)) return;
        CompoundTag identity = source.getPersistentData().getCompound(IDENTITY_TAG).copy();
        if (identity.isEmpty() && source instanceof FakePlayer player) {
            if (player.hasUsername()) identity.putString("Username", player.getUsername().getCombinedNames());
            if (player.getProfile() != null) identity.put("Profile", NbtUtils.writeGameProfile(new CompoundTag(), player.getProfile()));
        }
        // A possession replacement already has the identity supplied by the guarded Smart NPC bridge.
        if (replacement.getPersistentData().contains(IDENTITY_TAG, Tag.TAG_COMPOUND)) {
            identity = replacement.getPersistentData().getCompound(IDENTITY_TAG).copy();
        }
        restoreIdentity(replacement, identity);
        HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> source),
                new ClientboundHerobrineTransformation(source.getId(), source.getUUID(), replacement.getId(), replacement.getUUID(), DURATION_TICKS, identity));
    }

    public static void restoreIdentity(LivingEntity replacement, CompoundTag identity) {
        if (identity.isEmpty()) return;
        replacement.getPersistentData().put(IDENTITY_TAG, identity.copy());
        if (replacement instanceof FakePlayer player) {
            if (!identity.getString("Username").isBlank()) player.setUsername(identity.getString("Username"));
            if (identity.contains("Profile", Tag.TAG_COMPOUND)) player.setPossessionProfile(NbtUtils.readGameProfile(identity.getCompound("Profile")));
        }
    }
}
