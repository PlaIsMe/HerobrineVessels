package com.pla.herobrine_vessels.spawnhandler;

import com.pla.annoyinglib.clazz.Difficulty;
import com.pla.herobrine_vessels.util.HerobrineSpeech;
import com.pla.herobrine_vessels.util.ShrineIntro;
import com.pla.herobrine_vessels.world.RealmCinematicShots;
import com.pla.herobrine_vessels.network.ClientboundRealmCinematic;
import com.pla.annoyinglib.util.ProgressionUtil;
import com.pla.annoyinglib.world.WorldEventQueue;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;
import com.pla.herobrine_vessels.network.ClientboundInvasionCountdown;
import com.pla.herobrine_vessels.world.RealmProgression;
import com.pla.herobrine_vessels.world.ShrineRitual;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.UUID;

public final class HerobrineWorldEvents {
    public static final ResourceLocation INVASION = ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "herobrine_invasion");
    public static final ResourceLocation ARRIVE = ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "herobrine_arrive");
    public static final int WARNING_TICKS = 600;
    private HerobrineWorldEvents() {}

    public static void register() {
        WorldEventQueue.register(INVASION, new Invasion());
        WorldEventQueue.register(ARRIVE, new Arrive());
        ShrineRitual.register();
    }

    public static boolean pending(ServerLevel level, UUID id, ResourceLocation type) {
        var entry = WorldEventQueue.get(level).find(id);
        return entry != null && !entry.active() && type.equals(entry.type());
    }

    public static boolean queueInvasion(ServerLevel level, UUID id, HerobrineInvasionArrival.SearchResult search,
                                        boolean natural, boolean fixed, int ticks, boolean create, InvasionCompanions companions) {
        if (search.landing() == null) return false;
        CompoundTag data = new CompoundTag();
        writeSite(data, search.landing());
        data.putDouble("AnchorX", search.anchor().x);
        data.putDouble("AnchorY", search.anchor().y);
        data.putDouble("AnchorZ", search.anchor().z);
        if (search.targetId() != null) data.putUUID("Target", search.targetId());
        data.putBoolean("Natural", natural);
        data.putBoolean("Fixed", fixed);
        data.putBoolean("CreateGreg", create);
        ListTag list = new ListTag();
        companions.companions().forEach(name -> list.add(StringTag.valueOf(name)));
        data.put("Companions", list);
        data.putBoolean("FillClones", companions.fillClones());
        return WorldEventQueue.get(level).schedule(level, INVASION, id, ticks, data);
    }

    public static boolean queueArrival(ServerLevel level, UUID id, Vec3 center, float yaw, int ticks, boolean shrine) {
        CompoundTag data = new CompoundTag();
        writeSite(data, new HerobrineInvasionArrival.Landing(center, yaw));
        data.putBoolean("Shrine", shrine);
        data.putInt("WarningTicks", ticks);
        return WorldEventQueue.get(level).schedule(level, ARRIVE, id, ticks, data);
    }

    public static boolean spawnShrineGod(ServerLevel level, UUID id, Vec3 center, float yaw) {
        return RealmProgression.get(level.getServer()).canSpawnGod()
                && spawnGod(level, id, new HerobrineInvasionArrival.Landing(center, yaw), true) != null;
    }

    private static int shrineCameraTicks() {
        return ShrineIntro.duration() + HerobrineSpeech.INTRO_TICKS - HerobrineSpeech.ASCENT_TICKS + 30;
    }

    private static HerobrineEntity spawnGod(ServerLevel level, UUID id, HerobrineInvasionArrival.Landing site, boolean shrine) {
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL
                || !level.hasChunkAt(BlockPos.containing(site.center()))
                || RealmProgression.get(level.getServer()).isDefeated()) return null;
        HerobrineEntity god = HerobrineVesselsModEntities.HEROBRINE.get().create(level);
        if (god == null) return null;
        god.setUUID(id);
        god.moveTo(site.center().x, site.center().y, site.center().z, site.yaw(), 0);
        god.beginArrival(shrine);
        if (!level.addFreshEntity(god)) return null;
        god.bindArrivalTimer(level);
        return god;
    }

    private static void writeSite(CompoundTag data, HerobrineInvasionArrival.Landing site) {
        data.putDouble("X", site.center().x);
        data.putDouble("Y", site.center().y);
        data.putDouble("Z", site.center().z);
        data.putFloat("Yaw", site.yaw());
    }

    private static HerobrineInvasionArrival.Landing site(CompoundTag data) {
        return new HerobrineInvasionArrival.Landing(new Vec3(data.getDouble("X"), data.getDouble("Y"), data.getDouble("Z")), data.getFloat("Yaw"));
    }

    private static void countdown(ServerLevel level, WorldEventQueue.Entry event, long deadline) {
        boolean god = event.type().equals(ARRIVE);
        Vec3 center = site(event.data()).center();
        double radius = god ? 64 : 30;
        ListTag viewers = event.data().getList("Viewers", Tag.TAG_STRING);
        for (ServerPlayer player : level.players()) {
            StringTag viewer = StringTag.valueOf(player.getStringUUID());
            if (player.distanceToSqr(center) > radius * radius && !viewers.contains(viewer)) continue;
            if (!viewers.contains(viewer)) viewers.add(viewer);
            PacketDistributor.sendToPlayer(player, new ClientboundInvasionCountdown(level.dimension().location(), event.id(), deadline, god));
        }
        event.data().put("Viewers", viewers);
    }

    private static void focus(ServerLevel level, WorldEventQueue.Entry event, int ticks) {
        var site = site(event.data());
        Entity existing = level.getEntity(event.id());
        RealmCinematicShots.focusNearby(level, existing == null ? -1 : existing.getId(), event.id(),
                site.center().add(0, 1.1, 0), site.yaw(), 30, ticks, 20,
                event.type().equals(ARRIVE) ? ClientboundRealmCinematic.GOD_ARRIVE : ClientboundRealmCinematic.INVASION);
    }

    private static final class Invasion implements WorldEventQueue.Handler {
        private boolean valid(ServerLevel level, WorldEventQueue.Entry event) {
            if (RealmProgression.get(level.getServer()).isDefeated() || !ProgressionUtil.isDifficulty(level.getServer(), Difficulty.HARD)) return false;
            if (event.data().getBoolean("CreateGreg")) return event.id().equals(GregData.get(level).getActiveId());
            return level.getEntity(event.id()) instanceof HerobrineGregEntity greg && greg.isAlive() && greg.getHealth() > 2
                    && !greg.isHooked() && (!event.data().getBoolean("Natural") || !greg.isDay(level));
        }

        @Override public boolean pre(ServerLevel level, WorldEventQueue.Entry event, long remaining) {
            if (!valid(level, event)) return false;
            CompoundTag data = event.data();
            if (remaining == WARNING_TICKS) notice(level, data, "invasion_warning");
            if (remaining <= 100 && !data.getBoolean("CheckedTarget")) {
                Entity target = data.hasUUID("Target") ? level.getEntity(data.getUUID("Target")) : null;
                if (data.hasUUID("Target") && (target == null || !target.isAlive() || target instanceof Player p && p.isSpectator())) return false;
                if (!data.getBoolean("Fixed")) {
                    Vec3 anchor = target != null ? target.position() : new Vec3(data.getDouble("AnchorX"), data.getDouble("AnchorY"), data.getDouble("AnchorZ"));
                    var landing = HerobrineInvasionArrival.findInvasionAround(level, anchor);
                    if (landing == null) return false;
                    writeSite(data, landing);
                }
                if (HerobrineInvasionArrival.availableFormation(level, site(data)) == null) return false;
                data.putBoolean("CheckedTarget", true);
            }
            if (remaining <= 100) countdown(level, event, event.deadline());
            if (remaining == 40) level.playSound(null, BlockPos.containing(site(data).center()),
                    HerobrineVesselsModSounds.PORTAL_TRANSPORT.get(), SoundSource.HOSTILE, 1, 1);
            if (remaining == 20) focus(level, event, 140);
            return true;
        }

        @Override public void start(ServerLevel level, WorldEventQueue.Entry event) {
            var landing = site(event.data());
            var formation = HerobrineInvasionArrival.availableFormation(level, landing);
            if (!valid(level, event) || formation == null) { cancelled(level, event); return; }
            boolean create = event.data().getBoolean("CreateGreg");
            HerobrineGregEntity greg;
            if (create) {
                greg = HerobrineVesselsModEntities.HEROBRINE_GREG.get().create(level);
                if (greg == null) { cancelled(level, event); return; }
                greg.setUUID(event.id());
                Vec3 buried = formation.greg().add(0, -2, 0);
                greg.moveTo(buried.x, buried.y, buried.z, landing.yaw(), 0);
                greg.finalizeSpawn(level, level.getCurrentDifficultyAt(greg.blockPosition()), MobSpawnType.COMMAND, null);
                if (greg.isRemoved() || !level.addFreshEntity(greg)) { cancelled(level, event); return; }
            } else greg = (HerobrineGregEntity) level.getEntity(event.id());
            var names = event.data().getList("Companions", Tag.TAG_STRING).stream().map(Tag::getAsString)
                    .filter(InvasionCompanions.SUPPORTED::contains).limit(InvasionCompanions.MAX_COMPANIONS).toList();
            if (greg.beginInvasionArrival(landing, new InvasionCompanions(names, event.data().getBoolean("FillClones")))) {
                countdown(level, event, 0);
            } else {
                if (create) greg.discard();
                cancelled(level, event);
            }
        }

        @Override public void active(ServerLevel level, WorldEventQueue.Entry event, long remaining) {
            HerobrineInvasion.get(level).update(level, event.id(), event.deadline());
        }

        @Override public void end(ServerLevel level, WorldEventQueue.Entry event) {
            HerobrineInvasion.get(level).end(event.id());
        }

        private void notice(ServerLevel level, CompoundTag data, String key) {
            for (ServerPlayer player : level.players()) if (player.distanceToSqr(site(data).center()) <= 900)
                player.sendSystemMessage(Component.translatable("event.herobrine_vessels." + key).withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        @Override public void cancelled(ServerLevel level, WorldEventQueue.Entry event) {
            if (event.active()) { end(level, event); return; }
            countdown(level, event, -1);
            notice(level, event.data(), "invasion_cancelled");
            if (event.data().getBoolean("CreateGreg")) GregData.get(level).releaseIfMatches(level, event.id());
        }
    }

    private static final class Arrive implements WorldEventQueue.Handler {
        @Override public boolean pre(ServerLevel level, WorldEventQueue.Entry event, long remaining) {
            if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL
                    || RealmProgression.get(level.getServer()).isDefeated()) return false;
            var data = event.data();
            Vec3 center = site(data).center();
            boolean shrine = data.getBoolean("Shrine");
            if (remaining == data.getInt("WarningTicks")) {
                if (shrine) focus(level, event, data.getInt("WarningTicks") + shrineCameraTicks());
                else for (ServerPlayer player : level.players()) if (player.distanceToSqr(center) <= 48 * 48)
                    player.sendSystemMessage(Component.translatable("event.herobrine_vessels.god_warning", remaining / 20).withStyle(ChatFormatting.RED));
            }
            if (remaining <= 100) countdown(level, event, event.deadline());
            if (remaining == 100) level.playSound(null, BlockPos.containing(center), HerobrineVesselsModSounds.HEROBRINE_ARRIVE.get(), SoundSource.HOSTILE, 2, .8F);
            if (remaining == 20 && !shrine) focus(level, event, 20 + HerobrineSpeech.INTRO_TICKS + 30);
            return true;
        }

        @Override public void start(ServerLevel level, WorldEventQueue.Entry event) {
            if (spawnGod(level, event.id(), site(event.data()), event.data().getBoolean("Shrine")) == null) cancelled(level, event);
            else countdown(level, event, 0);
        }

        @Override public void active(ServerLevel level, WorldEventQueue.Entry event, long remaining) {
            if (level.getEntity(event.id()) instanceof HerobrineEntity god) god.setArrivalDeadline(event.deadline());
        }

        @Override public void end(ServerLevel level, WorldEventQueue.Entry event) {
            if (level.getEntity(event.id()) instanceof HerobrineEntity god) god.endArrival();
        }

        @Override public void cancelled(ServerLevel level, WorldEventQueue.Entry event) {
            if (event.active()) return;
            RealmProgression.get(level.getServer()).releaseArrival(event.id());
            countdown(level, event, -1);
        }
    }
}
