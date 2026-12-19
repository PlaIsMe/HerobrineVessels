package com.pla.herobrine_vessels.world;

import com.pla.annoyinglib.util.ItemStackData;

import com.pla.annoyinglib.util.ProfileData;

import net.minecraft.core.HolderLookup;

import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import org.jetbrains.annotations.Nullable;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.annoyinglib.init.AnnoyingLibModItems;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.herobrine_vessels.clazz.NullWeapon;
import com.pla.herobrine_vessels.config.HerobrineVesselsConfig;
import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import com.pla.herobrine_vessels.spawnhandler.HerobrineInvasion;
import com.pla.herobrine_vessels.util.HerobrinePortalUtil;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.network.ClientboundPlayerPossession;
import com.pla.herobrine_vessels.util.HerobrineTransformation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.*;

/** Server-owned possession sessions. The cargo belongs to the vessel, never to its spectator. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class PlayerPossession extends SavedData {
    public static final String OWNER = "PossessedPlayerOwner";
    private static final String CARGO = "PossessedPlayerCargo";
    private static final String DATA_NAME = "herobrine_player_possessions";
    private static final Set<UUID> CHANGING = new HashSet<>();
    private final Map<UUID, Session> sessions = new HashMap<>();

    private static final class Session {
        UUID player, vessel;
        ResourceKey<Level> dimension;
        Vec3 position;
        GameType originalMode;
        int selected, missingTicks, xpLevel, xpTotal;
        float xpProgress;
        boolean xpStored;
        long mountAt;
        boolean finished, releaseRequested, freedByVictory;
        final List<ItemStack> inventory = new ArrayList<>();

        CompoundTag save(HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Player", player); tag.putUUID("Vessel", vessel);
            tag.putString("Dimension", dimension.location().toString());
            tag.putDouble("X", position.x); tag.putDouble("Y", position.y); tag.putDouble("Z", position.z);
            tag.putInt("Mode", originalMode.getId()); tag.putInt("Selected", selected);
            tag.putLong("MountAt", mountAt); tag.putBoolean("Finished", finished);
            tag.putBoolean("ReleaseRequested", releaseRequested); tag.putBoolean("FreedByVictory", freedByVictory);
            tag.putBoolean("XpStored", xpStored); tag.putInt("XpLevel", xpLevel);
            tag.putInt("XpTotal", xpTotal); tag.putFloat("XpProgress", xpProgress);
            ListTag items = new ListTag();
            for (ItemStack stack : inventory) items.add(stack.saveOptional(registries));
            tag.put("Inventory", items);
            return tag;
        }

        static Session load(CompoundTag tag, HolderLookup.Provider registries) {
            Session session = new Session();
            session.player = tag.getUUID("Player"); session.vessel = tag.getUUID("Vessel");
            session.dimension = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(tag.getString("Dimension")));
            session.position = new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"));
            session.originalMode = GameType.byId(tag.getInt("Mode"));
            session.selected = Math.max(0, Math.min(8, tag.getInt("Selected")));
            session.mountAt = tag.getLong("MountAt"); session.finished = tag.getBoolean("Finished");
            session.releaseRequested = tag.getBoolean("ReleaseRequested"); session.freedByVictory = tag.getBoolean("FreedByVictory");
            session.xpStored = tag.getBoolean("XpStored"); session.xpLevel = tag.getInt("XpLevel");
            session.xpTotal = tag.getInt("XpTotal"); session.xpProgress = tag.getFloat("XpProgress");
            ListTag items = tag.getList("Inventory", Tag.TAG_COMPOUND);
            for (int i=0; i<41; i++) session.inventory.add(i<items.size() ? ItemStackData.parseSaved(registries, items.getCompound(i)) : ItemStack.EMPTY);
            return session;
        }
    }

    public static PlayerPossession get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(PlayerPossession::new, (tag, registries) -> PlayerPossession.load(tag, registries), null), DATA_NAME);
    }

    public static PlayerPossession load(CompoundTag tag, HolderLookup.Provider registries) {
        PlayerPossession data = new PlayerPossession();
        ListTag entries = tag.getList("Sessions", Tag.TAG_COMPOUND);
        for (int i=0; i<entries.size(); i++) {
            Session session = Session.load(entries.getCompound(i), registries);
            data.sessions.put(session.player, session);
        }
        return data;
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        for (Session session : sessions.values()) entries.add(session.save(registries));
        tag.put("Sessions", entries);
        return tag;
    }

    public static boolean isVessel(Entity entity) { return entity.getPersistentData().hasUUID(OWNER); }
    public static boolean isPossessed(ServerPlayer player) { return get(player.server).sessions.containsKey(player.getUUID()); }
    public static boolean allowCameraChange(ServerPlayer player, Entity target) {
        if (CHANGING.contains(player.getUUID()) || player.isCreative()) return true;
        Session session=get(player.server).sessions.get(player.getUUID());
        return session==null || session.finished || target!=null && session.vessel.equals(target.getUUID());
    }

    /** Called only after Forge has dispatched the player's death event and allowed death to proceed. */
    public static boolean tryReplaceDeath(ServerPlayer player, DamageSource source) {
        if (player instanceof FakePlayer || player.isRemoved() || player.getHealth() > 0 || player.isCreative()
                || player.isSpectator() || RealmProgression.inRealm(player) || isPossessed(player)) return false;

        Entity attacker = source.getEntity();
        if (attacker instanceof NullWeapon weapon) attacker = weapon.getGodSummoner();
        return attacker instanceof Mob owner && owner.isAlive() && owner.level() == player.level()
                && canPossessPlayers(owner)
                && owner.getRandom().nextDouble() < HerobrineVesselsConfig.HEROBRINE_POSSESS_RATE.get()
                && begin(owner, player);
    }

    private static boolean canPossessPlayers(Mob owner) {
        if (owner instanceof HerobrineEntity god) return god.phase() == 1;
        if (owner instanceof HerobrineGregEntity greg) {
            return !greg.isHooked() && (greg.isUseHerobrineTexture() || greg.isSupportingHerobrine());
        }
        return owner instanceof HerobrineMob;
    }

    static boolean possessByCommand(ServerPlayer player) {
        return !(player instanceof FakePlayer) && player.isAlive() && !player.isCreative()
                && !player.isSpectator() && !isPossessed(player) && begin(null, player);
    }

    private static boolean begin(@Nullable Mob owner, ServerPlayer player) {
        if (RealmProgression.inRealm(player)) return false;
        ServerLevel level = player.serverLevel();
        Mob clone = level.random.nextBoolean() ? HerobrineVesselsModEntities.LOW_HEROBRINE_CLONE.get().create(level)
                : HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get().create(level);
        if (clone == null) return false;
        clone.moveTo(player.getX(),player.getY(),player.getZ(),player.getYRot(),player.getXRot());
        clone.getPersistentData().putUUID(OWNER, player.getUUID());
        if (owner != null) clone.getPersistentData().putUUID("TrueHerobrineMaster", owner.getUUID());
        CompoundTag identity = new CompoundTag();
        identity.putString("Username",player.getGameProfile().getName());
        identity.put("Profile",ProfileData.write(player.getGameProfile()));
        HerobrineTransformation.restoreIdentity(clone,identity);
        clone.finalizeSpawn(level,level.getCurrentDifficultyAt(clone.blockPosition()),MobSpawnType.MOB_SUMMONED,null);
        clone.setPersistenceRequired(); clone.setCanPickUpLoot(false);
        // Adding must succeed before the player loses any items.
        if (!level.addFreshEntity(clone)) return false;
        if (player.getHealth() <= 0) player.setHealth(1);
        player.closeContainer();
        Session session = new Session();
        session.player=player.getUUID(); session.vessel=clone.getUUID(); session.dimension=level.dimension();
        session.position=clone.position(); session.originalMode=player.gameMode.getGameModeForPlayer();
        session.selected=player.getInventory().selected;
        session.xpStored=true; session.xpLevel=player.experienceLevel;
        session.xpTotal=player.totalExperience; session.xpProgress=player.experienceProgress;
        session.mountAt=level.getGameTime()+HerobrineTransformation.DURATION_TICKS;
        for (int i=0; i<41; i++) session.inventory.add(player.getInventory().getItem(i).copy());
        for (EquipmentSlot slot : PLAYER_EQUIPMENT) {
            clone.setItemSlot(slot,session.inventory.get(inventorySlot(session,slot)));
            clone.setDropChance(slot,0);
        }
        PlayerPossession data=get(player.server);
        data.sessions.put(session.player,session); data.setDirty();
        clone.getPersistentData().put(CARGO,session.save(clone.registryAccess()));
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastChanges();
        player.containerMenu.broadcastChanges();
        HerobrineTransformation.begin(player,clone);
        change(player, () -> player.setGameMode(GameType.SPECTATOR));
        HerobrineInvasion.joinNearbyPossessed(clone);
        send(player,clone.getId());
        RealmCinematicShots.possession(player, clone);
        return true;
    }

    private static final EquipmentSlot[] PLAYER_EQUIPMENT = {
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET,
            EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    };

    private static int inventorySlot(Session session, EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> session.selected;
            case OFFHAND -> 40;
            case FEET -> 36;
            case LEGS -> 37;
            case CHEST -> 38;
            case HEAD -> 39;
            case BODY -> throw new IllegalArgumentException("Player vessels do not use animal body equipment");
        };
    }

    private static void snapshot(Session session, Mob clone) {
        session.dimension=clone.level().dimension(); session.position=clone.position();
        for (EquipmentSlot slot : PLAYER_EQUIPMENT) session.inventory.set(inventorySlot(session,slot),clone.getItemBySlot(slot).copy());
        clone.getPersistentData().put(CARGO,session.save(clone.registryAccess()));
    }

    /** Called before low-clone legacy death replacement logic; actual player vessels have no NPC corpse. */
    public static void vesselDied(Mob clone) {
        if (!(clone.level() instanceof ServerLevel level) || !isVessel(clone)) return;
        PlayerPossession data=get(level.getServer());
        Session session=data.sessions.get(clone.getPersistentData().getUUID(OWNER));
        if (session != null && session.vessel.equals(clone.getUUID())) data.finish(session,clone,true);
    }

    private void finish(Session session, Mob clone, boolean killPlayer) {
        if (session.finished) return;
        MinecraftServer server=clone == null ? ServerLifecycleHooks.getCurrentServer() : clone.getServer();
        if (server == null) return;
        if (clone != null) snapshot(session,clone);
        session.finished=true; setDirty();
        ServerLevel level=server.getLevel(session.dimension);
        if (level == null) level=server.overworld();
        level.getChunkAt(BlockPos.containing(session.position));
        if (session.dimension != VesselsRealm.KEY) {
            // Outside the realm, the vessel itself drops the transferred cargo.
            for (int i=0; i<session.inventory.size(); i++) {
                ItemStack stack=session.inventory.set(i,ItemStack.EMPTY);
                if (stack.isEmpty()) continue;
                ItemEntity item=new ItemEntity(level,session.position.x,session.position.y+0.25,session.position.z,stack);
                item.setDefaultPickUpDelay(); level.addFreshEntity(item);
            }
        }
        if (clone != null) {
            for (EquipmentSlot slot : PLAYER_EQUIPMENT) clone.setItemSlot(slot,ItemStack.EMPTY);
            clone.getPersistentData().remove(CARGO);
        }
        ServerPlayer player=server.getPlayerList().getPlayer(session.player);
        if (player != null) releasePlayer(player,session,killPlayer && !player.isCreative());
    }

    private void releasePlayer(ServerPlayer player, Session session, boolean die) {
        detachPlayer(player, session, true);
        if (session.finished && session.dimension == VesselsRealm.KEY) {
            // Put the cargo back on the player before vanilla decides whether to keep or drop it.
            restoreCargo(player, session);
        }
        if (!die) syncActiveEffects(player);
        if (die && player.isAlive()) {
            player.invulnerableTime=0;
            player.hurt(player.damageSources().genericKill(),Float.MAX_VALUE);
        }
    }

    private void detachPlayer(ServerPlayer player, Session session, boolean moveToVessel) {
        sessions.remove(session.player); setDirty();
        send(player,-1);
        change(player, () -> {
            player.setCamera(player); player.stopRiding();
            if (moveToVessel) {
                ServerLevel level=player.server.getLevel(session.dimension);
                if (level != null) player.teleportTo(level,session.position.x,session.position.y,session.position.z,player.getYRot(),player.getXRot());
            }
            if (!player.isCreative()) player.setGameMode(session.originalMode==GameType.SPECTATOR ? GameType.SURVIVAL : session.originalMode);
        });
    }

    static void prepareRealmDeath(ServerPlayer player) {
        PlayerPossession data = get(player.server);
        Session session = data.sessions.get(player.getUUID());
        if (session == null) return;
        ServerLevel level = player.server.getLevel(session.dimension);
        Entity vessel = level == null ? null : level.getEntity(session.vessel);
        if (!session.finished && vessel instanceof Mob clone) {
            snapshot(session, clone);
            // Detach ownership before removal so the vessel cannot release or drop the same cargo.
            clone.getPersistentData().remove(OWNER);
            clone.getPersistentData().remove(CARGO);
            clone.discard();
        }
        data.detachPlayer(player, session, false);
        restoreCargo(player, session);
    }

    /** Command-style dimension teleports rebuild the client player without resending its effects. */
    private static void syncActiveEffects(ServerPlayer player) {
        // Send the authoritative instances without removing/reapplying them on the server:
        // infinite durations, hidden icons, effect chains and attribute modifiers stay intact.
        for (var effect : player.getActiveEffects())
            player.connection.send(new ClientboundUpdateMobEffectPacket(player.getId(), effect, false));
    }

    @SubscribeEvent public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && (event.getFrom() == VesselsRealm.KEY || event.getTo() == VesselsRealm.KEY || isPossessed(player)))
            syncActiveEffects(player);
    }

    /** Only the packet sender's own session may be released. */
    public static void requestRelease(ServerPlayer player) {
        PlayerPossession data=get(player.server);
        Session session=data.sessions.get(player.getUUID());
        if (session == null) return;
        ServerLevel level=player.server.getLevel(session.dimension);
        Entity entity=level == null ? null : level.getEntity(session.vessel);
        if (entity instanceof Mob clone) {
            if (!session.finished && clone.isAlive() && data.restoreWithTotem(player, session, clone)) return;
            data.finish(session,clone,!player.isCreative());
            clone.setHealth(0); clone.die(clone.damageSources().genericKill());
        } else { session.releaseRequested=true; data.setDirty(); }
    }

    /** Keep offline owners' saved cargo for login while removing their vessels immediately. */
    static void freeAllAfterVictory(MinecraftServer server, Map<UUID, Mob> vessels) {
        PlayerPossession data = get(server);
        for (Session session : new ArrayList<>(data.sessions.values())) {
            if (session.finished) continue;
            session.freedByVictory = true;
            ServerPlayer player = server.getPlayerList().getPlayer(session.player);
            Mob clone = vessels.get(session.vessel);
            if (clone != null) {
                if (player != null) {
                    data.restore(player, session, clone, false);
                    continue;
                }
                snapshot(session, clone);
                clone.getPersistentData().remove(OWNER);
                clone.discard();
            }
            if (player != null) data.restoreSavedCargo(player, session);
        }
        data.setDirty();
    }

    public static void restoreAfterVictory(ServerPlayer player) {
        PlayerPossession data = get(player.server);
        Session session = data.sessions.get(player.getUUID());
        if (session == null) return;
        ServerLevel level = player.server.getLevel(session.dimension);
        if (level == null) return;
        level.getChunkAt(BlockPos.containing(session.position));
        if (level.getEntity(session.vessel) instanceof Mob clone) data.restore(player, session, clone, false);
    }

    private boolean restoreWithTotem(ServerPlayer player, Session session, Mob clone) { return restore(player, session, clone, true); }
    private boolean restore(ServerPlayer player, Session session, Mob clone, boolean consumeTotem) {
        snapshot(session, clone);
        ItemStack totem = session.inventory.stream().filter(stack -> stack.is(AnnoyingLibModItems.ENCHANTED_TOTEM_OF_UNDYING.get()))
                .findFirst().orElse(ItemStack.EMPTY);
        if (consumeTotem && totem.isEmpty()) return false;
        if (consumeTotem) totem.shrink(1);
        // Remove ownership before the outgoing vessel is discarded: no cargo drops or death event.
        sessions.remove(session.player); setDirty();
        for (EquipmentSlot slot : PLAYER_EQUIPMENT) clone.setItemSlot(slot, ItemStack.EMPTY);
        clone.getPersistentData().remove(CARGO);
        boolean sinking = clone.getPersistentData().getBoolean(HerobrinePortalUtil.NBT_SINKING);
        HerobrinePortalUtil.cancelSinkTransition(clone);
        // Releasing during recall must not leave the restored player buried in the floor.
        if (sinking) for (int step = 0; step < 10; step++) {
            if (clone.level().noCollision(clone, clone.getBoundingBox().move(session.position.subtract(clone.position())))) break;
            session.position = session.position.add(0, .5, 0);
        }
        restoreSavedCargo(player, session);
        HerobrineTransformation.begin(clone, player);
        player.connection.send(new ClientboundEntityEventPacket(player, (byte)35));
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1, 1);
        boolean bossEntry = clone.getPersistentData().getBoolean(RealmProgression.BOSS_ENTRY);
        clone.discard();
        if (consumeTotem) RealmProgression.restored(player, bossEntry);
        return true;
    }

    private void restoreSavedCargo(ServerPlayer player, Session session) {
        releasePlayer(player, session, false);
        restoreCargo(player, session);
        player.setHealth(player.getMaxHealth()); player.clearFire(); player.fallDistance = 0;
    }

    private static void restoreCargo(ServerPlayer player, Session session) {
        for (int i = 0; i < 41; i++) player.getInventory().setItem(i, session.inventory.get(i).copy());
        player.getInventory().selected = session.selected;
        if (session.xpStored) {
            player.experienceLevel = session.xpLevel; player.totalExperience = session.xpTotal;
            player.experienceProgress = session.xpProgress;
            player.setExperiencePoints(Math.round(session.xpProgress * player.getXpNeededForNextLevel()));
        }
        player.getInventory().setChanged(); player.inventoryMenu.broadcastChanges();
    }

    /** Greg recalls the vessel, its passenger and its saved cargo as one possession session. */
    public static boolean returnToRealm(Mob clone) {
        if (!(clone.level() instanceof ServerLevel source) || !isVessel(clone)) return false;
        PlayerPossession data = get(source.getServer());
        Session session = data.sessions.get(clone.getPersistentData().getUUID(OWNER));
        ServerLevel realm = source.getServer().getLevel(VesselsRealm.KEY);
        if (session == null || session.finished || realm == null) return false;
        snapshot(session, clone);
        Vec3 destination = VesselsRealm.prepareEntry(realm);
        ServerPlayer player = source.getServer().getPlayerList().getPlayer(session.player);
        if (player != null) change(player, () -> { player.setCamera(player); player.stopRiding(); });
        CompoundTag originalTags = clone.getPersistentData().copy();
        HerobrineInvasion.detachMember(clone);
        HerobrinePortalUtil.cancelSinkTransition(clone);
        Entity transferred = clone.changeDimension(new DimensionTransition(realm, destination, Vec3.ZERO, clone.getYRot(), 0, DimensionTransition.DO_NOTHING));
        if (!(transferred instanceof Mob vessel)) {
            clone.getPersistentData().merge(originalTags);
            return false;
        }
        session.vessel = vessel.getUUID(); session.mountAt = realm.getGameTime() + HerobrineTransformation.DURATION_TICKS;
        session.missingTicks = 0;
        snapshot(session, vessel); data.setDirty();
        if (player != null) {
            change(player, () -> player.teleportTo(realm, destination.x, destination.y, destination.z, player.getYRot(), 0));
            send(player, vessel.getId());
            RealmCinematicShots.send(player, vessel, destination.add(0, 1, 0), 1, 160);
        }
        return true;
    }

    private static void send(ServerPlayer player,int id) {
        PacketDistributor.sendToPlayer(player, new ClientboundPlayerPossession(id));
    }

    private static void change(ServerPlayer player,Runnable action) {
        CHANGING.add(player.getUUID());
        try { action.run(); } finally { CHANGING.remove(player.getUUID()); }
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {

        MinecraftServer server=ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        PlayerPossession data=get(server);
        for (Session session : new ArrayList<>(data.sessions.values())) {
            ServerPlayer player=server.getPlayerList().getPlayer(session.player);
            if (session.freedByVictory) {
                if (player != null) data.restoreSavedCargo(player, session);
                continue;
            }
            if (session.finished) {
                if (player != null) data.releasePlayer(player,session,!player.isCreative());
                continue;
            }
            ServerLevel level=server.getLevel(session.dimension);
            Entity entity=level == null ? null : level.getEntity(session.vessel);
            if (!(entity instanceof Mob clone) || !entity.isAlive()) {
                if (player != null) {
                    if (level != null && session.missingTicks==0) level.getChunkAt(BlockPos.containing(session.position));
                    if (++session.missingTicks>=200) data.finish(session,null,!player.isCreative());
                }
                continue;
            }
            session.missingTicks=0;
            if (server.getTickCount()%20==0) {
                snapshot(session,clone); HerobrineInvasion.joinNearbyPossessed(clone); data.setDirty();
            }
            if (player == null) continue;
            if (session.releaseRequested) { requestRelease(player); continue; }
            if (player.isCreative()) {
                data.finish(session,clone,false); clone.discard(); continue;
            }
            if (!player.isAlive()) { data.finish(session,clone,false); clone.discard(); continue; }
            if (!player.isSpectator()) change(player, () -> player.setGameMode(GameType.SPECTATOR));
            if (level.getGameTime()>=session.mountAt) {
                change(player, () -> {
                    if (player.level()!=clone.level() || player.distanceToSqr(clone)>16)
                        player.teleportTo((ServerLevel)clone.level(),clone.getX(),clone.getY(),clone.getZ(),player.getYRot(),player.getXRot());
                    if (player.getCamera()!=clone) player.setCamera(clone);
                    if (player.getVehicle()!=clone) player.startRiding(clone,true);
                });
            } else player.setPos(clone.getX(),clone.getY(),clone.getZ());
            if (server.getTickCount()%20==0) send(player,clone.getId());
        }
    }

    @SubscribeEvent public static void mounting(EntityMountEvent event) {
        if (!event.getLevel().isClientSide && event.isDismounting() && event.getEntityMounting() instanceof ServerPlayer player
                && !CHANGING.contains(player.getUUID()) && !player.isCreative() && player.isAlive() && isPossessed(player)
                && event.getEntityBeingMounted().isAlive()) event.setCanceled(true);
    }

    @SubscribeEvent public static void mode(PlayerEvent.PlayerChangeGameModeEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !CHANGING.contains(player.getUUID()) && isPossessed(player)
                && event.getNewGameMode()!=GameType.CREATIVE && event.getNewGameMode()!=GameType.SPECTATOR) event.setCanceled(true);
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Session session=get(player.server).sessions.get(player.getUUID());
        if (session != null && session.freedByVictory) {
            get(player.server).restoreSavedCargo(player, session);
            return;
        }
        if (session != null) {
            session.missingTicks=0; session.mountAt=0;
            if (!session.finished && !player.isCreative()) {
                player.getInventory().clearContent();
                player.inventoryMenu.broadcastChanges();
                change(player, () -> player.setGameMode(GameType.SPECTATOR));
            }
            send(player,0);
        }
        else send(player,-1);
    }

    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isPossessed(player))
            change(player, () -> { player.setCamera(player); player.stopRiding(); });
    }

    @SubscribeEvent public static void removed(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof Mob clone && isVessel(clone)
                && (clone.getRemovalReason()==Entity.RemovalReason.KILLED || clone.getRemovalReason()==Entity.RemovalReason.DISCARDED)) vesselDied(clone);
    }

    @SubscribeEvent public static void loaded(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob clone) || !isVessel(clone)) return;
        Session session=get(level.getServer()).sessions.get(clone.getPersistentData().getUUID(OWNER));
        if (session==null || session.finished || session.freedByVictory || !session.vessel.equals(clone.getUUID())) {
            // A stale vessel loaded after release must never drop a second copy of the cargo.
            // New vessels are added before the session is committed, and do not have cargo yet.
            if (!clone.getPersistentData().contains(CARGO)) return;
            for (EquipmentSlot slot:PLAYER_EQUIPMENT) clone.setItemSlot(slot,ItemStack.EMPTY);
            clone.getPersistentData().remove(CARGO);
            event.setCanceled(true);
            clone.discard();
        } else {
            session.dimension=level.dimension();
            session.position=clone.position();
            session.missingTicks=0;
            get(level.getServer()).setDirty();
        }
    }

    @SubscribeEvent public static void drops(LivingDropsEvent event) {
        if (isVessel(event.getEntity())) event.setCanceled(true);
    }
}
