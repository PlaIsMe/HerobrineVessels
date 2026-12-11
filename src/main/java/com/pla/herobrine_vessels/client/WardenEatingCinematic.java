package com.pla.herobrine_vessels.client;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.annoyinglib.client.camera.CinematicCameraController.ShotFrame;
import com.pla.annoyinglib.client.camera.CinematicCameraController.ShotPath;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.config.HerobrineVesselsClientConfig;
import com.pla.herobrine_vessels.entity.AvWarden;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.bus.api.SubscribeEvent;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Camera preference never owns the encounter or its audio. Every view samples the original server clock. */
@EventBusSubscriber(modid=HerobrineVessels.MOD_ID,value=Dist.CLIENT)
public final class WardenEatingCinematic {
    private record Pending(ClientboundCinematicCamera shot,long received) {}
    private static final Map<UUID, Pending> pending = new HashMap<>();
    private static final Set<UUID> offered = new HashSet<>();
    private static Object lastLevel;
    public static void queue(ClientboundCinematicCamera shot) {
        var level=Minecraft.getInstance().level;
        if (level!=null && !offered.contains(shot.subjectUuid())) pending.putIfAbsent(shot.subjectUuid(),new Pending(shot,level.getGameTime()));
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {

        var mc = Minecraft.getInstance();
        if (mc.level != lastLevel) { clear(); lastLevel=mc.level; }
        if (mc.level == null || mc.player == null) return;
        // Also handles late entity tracking and resumed saves, without replaying sound or auto-entering late.
        for (var entity : mc.level.entitiesForRendering()) if (entity instanceof AvWarden w && w.isConsuming()
                && w.consumptionAge(0) < AvWarden.CONSUMPTION_TICKS && mc.player.distanceToSqr(w) <= 48*48 && !offered.contains(w.getUUID())) {
            queue(new ClientboundCinematicCamera(mc.level.dimension().location(),w.getId(),w.getUUID(),w.position().add(0,1.4,0),w.getYRot(),AvWarden.CONSUMPTION_TICKS,6,true));
        }
        pending.entrySet().removeIf(entry -> {
            var shot=entry.getValue().shot();
            if (mc.level.getGameTime()-entry.getValue().received()>40) return true;
            if (!shot.dimension().equals(mc.level.dimension().location())) return true;
            if (!(mc.level.getEntity(shot.subjectId()) instanceof AvWarden w) || !w.getUUID().equals(shot.subjectUuid()) || !w.isConsuming()) return false;
            if (!w.isAlive() || w.consumptionAge(0) >= AvWarden.CONSUMPTION_TICKS) return true;
            boolean automatic=HerobrineVesselsClientConfig.HEROBRINE_WARDEN_EAT.get() && w.consumptionAge(0)<10 && mc.screen==null && mc.player.hurtTime==0;
            var path=new Path(w);
            if (CinematicCameraController.offer(shot,false,path,automatic) || CinematicCameraController.offer(shot,false,path,false)) { offered.add(w.getUUID()); return true; }
            return false;
        });
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { clear(); }
    private static void clear() { pending.clear(); offered.clear(); }

    public static final class Path implements ShotPath {
        private final AvWarden actor;
        public Path(AvWarden actor) { this.actor=actor; }
        @Override public int elapsedTicksOnEntry(ClientboundCinematicCamera shot) { return (int)actor.consumptionAge(0); }
        @Override public int durationFromSubjectTicks(ClientboundCinematicCamera shot) { return Math.max(1,AvWarden.CONSUMPTION_TICKS-(int)actor.consumptionAge(0)); }
        @Override public int returnTicks() { return 12; }
        @Override public boolean hidesViewer() { return true; }
        @Override public float letterboxFraction() { return 0; }
        @Override public double refocusMinimumDot() { return .95; }
        @Override public Vec3 refocusTarget(ClientboundCinematicCamera shot,Vec3 fallback) { return actor.position().add(0,1.5,0); }
        @Override public double cameraFov(long elapsed) { return seconds()<5.3667 ? 42 : 48; }
        @Override public double cameraRoll(long elapsed) {
            double t=seconds();
            if(t<2) return -3*Mth.clamp(t/2,0,1);
            if(t<5.3667) return -3;
            if(t<7.8667) return Mth.lerp(Mth.clamp((t-5.3667)/2.5,0,1),-5,-2);
            return -2;
        }
        private double seconds() { return actor.consumptionAge(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false))/20D; }
        // scene seconds, forward distance, side distance, camera Y, aim Y, aim forward.
        private static final double[][] KEYS={
                {0,6.4,2.6,1.7,1.05,.6},{1,6,2,1.7,1.25,.5},{1.99,5.6,1.1,1.25,1.25,.4},
                {2,4.2,.9,.75,.65,.6},{2.75,4.15,.75,1.05,1.05,.4},{3.5,4.05,.6,1.6,1.8,.2},
                {4.25,4,.45,2.05,2.55,0},{5.35,4,.4,2.05,2.55,0},
                {5.3667,3.85,.3,.65,1.35,.3},{6.15,3.9,.3,.8,1.45,.3},{6.75,3.65,.25,1.35,1.8,.2},
                {7.35,3.8,.2,1.45,1.85,.1},{7.85,3.8,.2,1.45,1.85,.1},
                {7.8667,4.7,.3,1.8,1.4,0},{8.4,4.7,.3,2,.5,.3},
                {9.3,4.7,.3,2,.2,.4},{10.4,4.7,.3,2,.2,.4}};
        @Override public ShotFrame frame(ClientboundCinematicCamera shot,long elapsed) {
            double time=seconds(); int i=0;
            while (i<KEYS.length-2 && time>=KEYS[i+1][0]) i++;
            double[] a=KEYS[i], b=KEYS[i+1];
            boolean cut=b[0]==2 || b[0]==5.3667 || b[0]==7.8667;
            double t=cut?0:Mth.clamp((time-a[0])/(b[0]-a[0]),0,1);
            double distance=Mth.lerp(t,a[1],b[1]),side=Mth.lerp(t,a[2],b[2]);
            double height=Mth.lerp(t,a[3],b[3]),aim=Mth.lerp(t,a[4],b[4]),front=Mth.lerp(t,a[5],b[5]);
            double yaw=Math.toRadians(shot.facingYaw()); Vec3 f=new Vec3(-Math.sin(yaw),0,Math.cos(yaw)),r=new Vec3(f.z,0,-f.x);
            Vec3 origin=actor.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
            return new ShotFrame(origin.add(f.scale(front)).add(0,aim,0),origin.add(f.scale(distance)).add(r.scale(side)).add(0,height,0));
        }
    }
    private WardenEatingCinematic() {}
}
