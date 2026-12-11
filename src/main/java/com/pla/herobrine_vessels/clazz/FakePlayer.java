package com.pla.herobrine_vessels.clazz;

import com.pla.annoyinglib.util.ProfileData;
import net.minecraft.core.UUIDUtil;

import net.minecraft.network.RegistryFriendlyByteBuf;

import com.mojang.authlib.GameProfile;
import com.pla.herobrine_vessels.world.VesselsRealm;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import org.jetbrains.annotations.NotNull;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class FakePlayer extends PathfinderMob implements IEntityWithComplexSpawn {
    private static final EntityDataAccessor<String> NAME = SynchedEntityData.defineId(FakePlayer.class, EntityDataSerializers.STRING);
    private static final List<FakePlayerName> HARDCODED_NAMES = List.of(
            new FakePlayerName("Gory_Moon"),
            new FakePlayerName("Darkosto"),
            new FakePlayerName("Darkere"),
            new FakePlayerName("Darkhax"),
            new FakePlayerName("Emberwalker"),
            new FakePlayerName("Gigabit101"),
            new FakePlayerName("Kamefrede"),
            new FakePlayerName("KnightMiner_"),
            new FakePlayerName("Lat"),
            new FakePlayerName("LexManos"),
            new FakePlayerName("Mrbysco"),
            new FakePlayerName("P3pp3rF1y"),
            new FakePlayerName("Ray"),
            new FakePlayerName("Ridanis"),
            new FakePlayerName("SOTMead"),
            new FakePlayerName("ShyNieke"),
            new FakePlayerName("SkySom"),
            new FakePlayerName("Soaryn"),
            new FakePlayerName("ValkyrieofNight"),
            new FakePlayerName("XCompWiz"),
            new FakePlayerName("DaReal_BingoBear"),
            new FakePlayerName("darkphan"),
            new FakePlayerName("direwolf20"),
            new FakePlayerName("dmodoomsirius"),
            new FakePlayerName("dmodoomsirius"),
            new FakePlayerName("malte0811"),
            new FakePlayerName("nekosune"),
            new FakePlayerName("neptunepink"),
            new FakePlayerName("vadis365"),
            new FakePlayerName("wyld"),
            new FakePlayerName("paulsoaresjr"),
            new FakePlayerName("Mhykol"),
            new FakePlayerName("Vswe"),
            new FakePlayerName("TurkeyDev"),
            new FakePlayerName("Gen_Deathrow"),
            new FakePlayerName("Sevadus")
    );

    private static final Queue<FakePlayerName> NAME_POOL = new ArrayDeque<>();
    private static final Queue<FakePlayer> PROFILE_QUEUE = new ConcurrentLinkedQueue<>();
    private static final Object PROFILE_LOCK = new Object();
    private static Thread profileThread;

    private volatile GameProfile profile;
    private volatile GameProfile possessionProfile;
    private String possessionProfileUsername;
    private volatile long profileRevision;
    private ResourceLocation skin;
    private ResourceLocation cape;
    private ResourceLocation elytra;
    private boolean skinAvailable;
    private boolean capeAvailable;
    private boolean elytraAvailable;
    private volatile boolean profileUpdateQueued;

    public double xCloakO;
    public double yCloakO;
    public double zCloakO;
    public double xCloak;
    public double yCloak;
    public double zCloak;

    public FakePlayer(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(NAME, "");
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (NAME.equals(key)) {
            if (this.possessionProfile != null && Objects.equals(this.possessionProfileUsername, this.entityData.get(NAME))) {
                this.profile = this.possessionProfile;
                return;
            }
            this.possessionProfile = null;
            this.possessionProfileUsername = null;
            this.profileRevision++;
            this.profile = null;
            this.clearTextureState();
            if (this.hasUsername()) {
                this.getProfile();
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && !this.hasUsername()) {
            this.ensureHardcodedUsername();
        }
        this.updateCapeMotion();
    }

    private void updateCapeMotion() {
        this.xCloakO = this.xCloak;
        this.yCloakO = this.yCloak;
        this.zCloakO = this.zCloak;
        double xDiff = this.getX() - this.xCloak;
        double yDiff = this.getY() - this.yCloak;
        double zDiff = this.getZ() - this.zCloak;
        double limit = 10.0D;

        if (xDiff > limit || xDiff < -limit) {
            this.xCloak = this.getX();
            this.xCloakO = this.xCloak;
        }
        if (yDiff > limit || yDiff < -limit) {
            this.yCloak = this.getY();
            this.yCloakO = this.yCloak;
        }
        if (zDiff > limit || zDiff < -limit) {
            this.zCloak = this.getZ();
            this.zCloakO = this.zCloak;
        }

        this.xCloak += xDiff * 0.25D;
        this.yCloak += yDiff * 0.25D;
        this.zCloak += zDiff * 0.25D;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, groupData);
        MinecraftServer server = level.getLevel().getServer();
        if (server == null || server.isSameThread()) {
            this.ensureHardcodedUsername();
        }
        return result;
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.hasUsername()) {
            tag.putString("Username", this.getUsername().getCombinedNames());
        }
        GameProfile currentProfile = this.profile;
        if (currentProfile != null && !currentProfile.getName().isBlank()
                && (!currentProfile.getProperties().isEmpty()
                || !UUIDUtil.createOfflinePlayerUUID(currentProfile.getName()).equals(currentProfile.getId()))) {
            tag.put("Profile", ProfileData.write(currentProfile));
        }
        if (this.possessionProfile != null) {
            tag.put("PossessionProfile", ProfileData.write(this.possessionProfile));
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        String username = tag.getString("Username");
        if (!StringUtil.isNullOrEmpty(username)) {
            this.setUsername(username);
        }
        if (tag.contains("Profile", CompoundTag.TAG_COMPOUND)) {
            this.setProfile(ProfileData.read(tag.getCompound("Profile")).orElse(null));
        }
        if (tag.contains("PossessionProfile", CompoundTag.TAG_COMPOUND)) {
            this.setPossessionProfile(ProfileData.read(tag.getCompound("PossessionProfile")).orElse(null));
        }
    }

    @Override
    public @Nullable Component getCustomName() {
        Component customName = super.getCustomName();
        if (customName != null && !customName.getString().isEmpty()) {
            return customName;
        }
        String displayName = this.getUsername().getDisplayName();
        return StringUtil.isNullOrEmpty(displayName) ? null : Component.literal(displayName);
    }

    @Override
    public boolean hasCustomName() {
        return super.hasCustomName() || !StringUtil.isNullOrEmpty(this.getUsername().getDisplayName());
    }

    @Override
    public @NotNull Component getDisplayName() {
        return this.getName();
    }

    public boolean hasUsername() {
        return !StringUtil.isNullOrEmpty(this.entityData.get(NAME));
    }

    public FakePlayerName getUsername() {
        if (!this.hasUsername() && !this.level().isClientSide()) {
            MinecraftServer server = this.level().getServer();
            if (server == null || server.isSameThread()) {
                this.ensureHardcodedUsername();
            }
        }
        return new FakePlayerName(this.entityData.get(NAME));
    }

    /** Defers shared name-pool mutation until the entity is running on the server thread. */
    protected void ensureHardcodedUsername() {
        if (!this.hasUsername()) {
            this.setUsername(nextHardcodedName(this.getRandom()));
        }
    }

    public void setUsername(String username) {
        this.setUsername(new FakePlayerName(username));
    }

    public void setUsername(FakePlayerName username) {
        FakePlayerName newName = username;
        if (newName == null || newName.isInvalid()) {
            MinecraftServer server = this.level().getServer();
            if (server != null && !server.isSameThread()) {
                return;
            }
            newName = nextHardcodedName(this.getRandom());
        }
        FakePlayerName oldName = this.hasUsername() ? this.getUsername() : null;

        if (!Objects.equals(oldName, newName)) {
            this.possessionProfile = null;
            this.possessionProfileUsername = null;
            this.profileRevision++;
        }

        useName(newName);
        this.entityData.set(NAME, newName.getCombinedNames());

        if (!Objects.equals(oldName, newName)) {
            this.profile = null;
            this.profileUpdateQueued = false;
            this.clearTextureState();
            this.getProfile();
        }
    }

    public @Nullable GameProfile getProfile() {
        if (this.possessionProfile != null) return this.possessionProfile;
        if (this.profile == null && this.hasUsername()) {
            this.profile = UUIDUtil.createOfflineProfile(this.getUsername().getSkinName());
            requestProfileUpdate(this);
        }
        return this.profile;
    }

    public void setProfile(@Nullable GameProfile profile) {
        if (this.possessionProfile != null) return;
        this.profileRevision++;
        this.profile = profile;
        this.profileUpdateQueued = false;
        this.clearTextureState();
    }

    /** Preserve a resolved possession identity against stale name-lookup completions and initial metadata. */
    public void setPossessionProfile(@Nullable GameProfile profile) {
        this.profileRevision++;
        this.possessionProfile = profile != null && (profile.getId() != null || profile.getProperties().containsKey("textures"))
                ? ProfileData.read(ProfileData.write(profile)).orElse(null) : null;
        this.possessionProfileUsername = this.possessionProfile == null ? null : this.entityData.get(NAME);
        this.profile = this.possessionProfile == null ? profile : this.possessionProfile;
        this.profileUpdateQueued = false;
        this.clearTextureState();
        if (this.possessionProfile == null && profile != null) requestProfileUpdate(this);
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        CompoundTag identity = this.getPersistentData().getCompound("PossessionIdentity").copy();
        if (this.possessionProfile != null) {
            identity.putString("Username", this.entityData.get(NAME));
            identity.put("Profile", ProfileData.write(this.possessionProfile));
        }
        buffer.writeNbt(identity);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer) {
        CompoundTag identity = buffer.readNbt();
        if (identity == null || identity.isEmpty()) return;
        this.getPersistentData().put("PossessionIdentity", identity.copy());
        if (!identity.getString("Username").isBlank()) this.setUsername(identity.getString("Username"));
        if (identity.contains("Profile", CompoundTag.TAG_COMPOUND)) {
            this.setPossessionProfile(ProfileData.read(identity.getCompound("Profile")).orElse(null));
        }
    }

    public boolean isTextureAvailable(MinecraftProfileTexture.Type type) {
        if (type == MinecraftProfileTexture.Type.SKIN) {
            return this.skinAvailable;
        }
        if (type == MinecraftProfileTexture.Type.ELYTRA) {
            return this.elytraAvailable;
        }
        return this.capeAvailable;
    }

    public @Nullable ResourceLocation getTexture(MinecraftProfileTexture.Type type) {
        if (type == MinecraftProfileTexture.Type.SKIN) {
            return this.skin;
        }
        if (type == MinecraftProfileTexture.Type.ELYTRA) {
            return this.elytra;
        }
        return this.cape;
    }

    public void setTexture(MinecraftProfileTexture.Type type, ResourceLocation location) {
        if (type == MinecraftProfileTexture.Type.SKIN) {
            this.skin = location;
            this.skinAvailable = true;
        } else if (type == MinecraftProfileTexture.Type.ELYTRA) {
            this.elytra = location;
            this.elytraAvailable = true;
        } else {
            this.cape = location;
            this.capeAvailable = true;
        }
    }

    private void clearTextureState() {
        this.skin = null;
        this.cape = null;
        this.elytra = null;
        this.skinAvailable = false;
        this.capeAvailable = false;
        this.elytraAvailable = false;
    }

    private static FakePlayerName nextHardcodedName(RandomSource random) {
        synchronized (NAME_POOL) {
            if (NAME_POOL.isEmpty()) {
                List<FakePlayerName> shuffled = new ArrayList<>(HARDCODED_NAMES);
                Collections.shuffle(shuffled, new java.util.Random(random.nextLong()));
                NAME_POOL.addAll(shuffled);
            }
            FakePlayerName name = NAME_POOL.poll();
            return name == null ? new FakePlayerName("Steve") : name;
        }
    }

    private static void useName(FakePlayerName name) {
        synchronized (NAME_POOL) {
            NAME_POOL.remove(name);
        }
    }

    public static String getRandomHardcodedName(RandomSource random) {
        return nextHardcodedName(random).getCombinedNames();
    }

    private static void requestProfileUpdate(FakePlayer entity) {
        if (entity.level().dimension() == VesselsRealm.KEY) {
            // Realm crowds use local skins, avoiding hundreds of concurrent SkullBlockEntity
            // profile/cache callbacks. A real possessed player's supplied profile wins.
            if (entity.possessionProfile == null && entity.profile != null) {
                entity.setPossessionProfile(UUIDUtil.createOfflineProfile(entity.profile.getName()));
            }
            return;
        }
        if (entity.profileUpdateQueued) {
            return;
        }
        entity.profileUpdateQueued = true;
        PROFILE_QUEUE.add(entity);
        synchronized (PROFILE_LOCK) {
            if (profileThread == null || profileThread.getState() == Thread.State.TERMINATED) {
                profileThread = new Thread(FakePlayer::runProfileUpdates, "HerobrineVessels FakePlayer Profile Updater");
                profileThread.setDaemon(true);
                profileThread.start();
            }
        }
    }

    private static void runProfileUpdates() {
        FakePlayer entity;
        while ((entity = PROFILE_QUEUE.poll()) != null) {
            GameProfile currentProfile = entity.profile;
            long revision = entity.profileRevision;
            if (currentProfile == null || entity.possessionProfile != null) {
                entity.profileUpdateQueued = false;
                continue;
            }
            try {
                FakePlayer target = entity;
                SkullBlockEntity.fetchGameProfile(currentProfile.getName()).whenCompleteAsync((resolved, error) -> {
                    if (target.possessionProfile == null && target.profileRevision == revision && target.profile == currentProfile) {
                        target.setProfile(error == null ? resolved.orElse(currentProfile) : currentProfile);
                    }
                }, SkullBlockEntity.CHECKED_MAIN_THREAD_EXECUTOR);
            } catch (Exception ignored) {
                entity.profileUpdateQueued = false;
            }
        }
    }

    public static final class FakePlayerName {
        private final String skinName;
        private final String displayName;

        public FakePlayerName(String combinedName) {
            String[] names = combinedName == null ? new String[] {""} : combinedName.split(":", 2);
            this.skinName = names[0];
            this.displayName = names.length > 1 && !StringUtil.isNullOrEmpty(names[1]) ? names[1] : null;
        }

        public FakePlayerName(String skinName, String displayName) {
            this.skinName = skinName;
            this.displayName = StringUtil.isNullOrEmpty(displayName) ? null : displayName;
        }

        public String getSkinName() {
            return this.skinName;
        }

        public String getDisplayName() {
            return StringUtil.isNullOrEmpty(this.displayName) ? this.skinName : this.displayName;
        }

        public String getCombinedNames() {
            if (StringUtil.isNullOrEmpty(this.displayName) || this.skinName.equals(this.displayName)) {
                return this.skinName;
            }
            return this.skinName + ":" + this.displayName;
        }

        public boolean isInvalid() {
            return StringUtil.isNullOrEmpty(this.skinName);
        }

        @Override
        public boolean equals(Object object) {
            return object instanceof FakePlayerName other && this.getCombinedNames().equals(other.getCombinedNames());
        }

        @Override
        public int hashCode() {
            return this.getCombinedNames().hashCode();
        }

        @Override
        public String toString() {
            return this.getCombinedNames();
        }
    }
}
