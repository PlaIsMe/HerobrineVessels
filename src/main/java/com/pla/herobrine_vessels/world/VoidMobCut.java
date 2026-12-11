package com.pla.herobrine_vessels.world;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.network.ClientboundVoidMobCut;
import com.pla.herobrine_vessels.util.VoidLiftMotion;
import com.pla.herobrine_vessels.util.VoidSlashFeedback;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/** Short-lived physical anchor. No NoAI, gravity or invulnerability flags are changed. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID)
public final class VoidMobCut {
    private static final String KEY = "VesselsVoidCut";
    private VoidMobCut() {}

    public static void begin(LivingEntity target, Vec3 point) {
        if (!(target.level() instanceof ServerLevel level) || target.isSpectator() || target.isRemoved()
                || target.getPersistentData().contains(KEY) || target.isPassenger()) return;
        CompoundTag tag = new CompoundTag();
        long start = level.getGameTime();
        Vec3 origin = target.position();
        double cutHeight = Mth.clamp(point.y - origin.y, 0.02, Math.max(0.03, target.getBbHeight() - 0.02));
        tag.putLong("Start", start);
        tag.putString("Dimension", level.dimension().location().toString());
        tag.putDouble("X", origin.x); tag.putDouble("Y", origin.y); tag.putDouble("Z", origin.z);
        tag.putFloat("Yaw", target.getYRot()); tag.putFloat("Pitch", target.getXRot());
        tag.putDouble("Cut", cutHeight);
        tag.putFloat("Lift", Mth.clamp(target.getBbHeight() * 0.48F, 0.4F, 1.5F));
        tag.putFloat("Tilt", (level.random.nextBoolean() ? 1 : -1) * (7 + level.random.nextFloat() * 6));
        if (target.isAlive()) target.getPersistentData().put(KEY, tag);
        HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> target), packet(target, tag));
        VoidSlashFeedback.mobCut(level, origin.add(0, cutHeight, 0), target.getBbWidth());
    }

    private static ClientboundVoidMobCut packet(LivingEntity entity, CompoundTag tag) {
        return new ClientboundVoidMobCut(entity.getId(), entity.getUUID(), tag.getLong("Start"),
                new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z")), tag.getDouble("Cut"),
                tag.getFloat("Lift"), tag.getFloat("Tilt"));
    }

    public static boolean isAnchored(LivingEntity entity) {
        if (!entity.getPersistentData().contains(KEY) || !entity.isAlive() || entity.isPassenger() || entity.isSpectator()) return false;
        CompoundTag tag = entity.getPersistentData().getCompound(KEY);
        long age = entity.level().getGameTime() - tag.getLong("Start");
        return age >= 0 && age < VoidLiftMotion.DURATION
                && entity.level().dimension().location().toString().equals(tag.getString("Dimension"))
                && entity.position().distanceToSqr(new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"))) <= 16;
    }

    public static void followRestoredGround(LivingEntity entity) {
        if (!entity.getPersistentData().contains(KEY) || !entity.isAlive()) return;
        CompoundTag tag = entity.getPersistentData().getCompound(KEY);
        tag.putDouble("X", entity.getX()); tag.putDouble("Y", entity.getY()); tag.putDouble("Z", entity.getZ());
        HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), packet(entity, tag));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level) || !entity.getPersistentData().contains(KEY)) return;
        CompoundTag tag = entity.getPersistentData().getCompound(KEY);
        long age = level.getGameTime() - tag.getLong("Start");
        Vec3 origin = new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"));
        if (!isAnchored(entity)) {
            entity.getPersistentData().remove(KEY);
            if (age >= VoidLiftMotion.DURATION && age < VoidLiftMotion.DURATION + 5 && entity.isAlive())
                VoidSlashFeedback.merge(level, origin.add(0, tag.getDouble("Cut"), 0), false);
            return;
        }
        entity.setPos(origin);
        entity.setDeltaMovement(Vec3.ZERO);
        if (!(entity instanceof Player)) { entity.setYRot(tag.getFloat("Yaw")); entity.setXRot(tag.getFloat("Pitch")); }
        entity.xxa = entity.yya = entity.zza = 0;
        if (entity instanceof Mob mob) mob.getNavigation().stop();
        // Keep fire, effects, damage cooldowns and death bookkeeping running while motion/AI are held.
        entity.baseTick();
        event.setCanceled(true);
    }

    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof LivingEntity living
                && living.getPersistentData().contains(KEY)) {
            HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), packet(living, living.getPersistentData().getCompound(KEY)));
        }
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isAnchored(player))
            HerobrineVessels.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), packet(player, player.getPersistentData().getCompound(KEY)));
    }

    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        event.getEntity().getPersistentData().remove(KEY);
    }
}
