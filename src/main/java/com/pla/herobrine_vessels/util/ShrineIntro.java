package com.pla.herobrine_vessels.util;

import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.herobrine_vessels.clazz.HerobrineMob;
import com.pla.herobrine_vessels.entity.HerobrineEntity;
import com.pla.herobrine_vessels.init.HerobrineVesselsModSounds;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public final class ShrineIntro {
    private static final String TICKS = "VesselsShrineIntroTicks";
    private static final String ORIGINAL_NO_AI = "VesselsShrineIntroNoAi";
    private static final String CAMERA_YAW = "VesselsShrineCameraYaw";
    private static final int CLONE_VOICE_DELAY_TICKS = 12;

    private ShrineIntro() {}

    public static int duration() {
        return RigAnimationSpecs.get(RigAnimationId.HEROBRINE_ANIMATE).durationTicks();
    }

    public static void prepare(Mob mob) {
        var data = mob.getPersistentData();
        data.putInt(TICKS, duration());
        data.putBoolean(ORIGINAL_NO_AI, mob.isNoAi());
        data.putFloat(CAMERA_YAW, mob.getYRot());
        mob.setNoAi(true);
    }

    public static void faceCamera(Mob mob) {
        var data = mob.getPersistentData();
        if (!data.contains(CAMERA_YAW)) return;
        float facing = data.getFloat(CAMERA_YAW);
        mob.setYRot(facing);
        mob.setYBodyRot(facing);
        mob.setYHeadRot(facing);
        mob.yRotO = mob.yBodyRotO = mob.yHeadRotO = facing;
    }

    public static void releaseFacing(Mob mob) {
        mob.getPersistentData().remove(CAMERA_YAW);
    }

    public static boolean pending(Mob mob) {
        return mob.getPersistentData().contains(TICKS);
    }

    /** Start on the first server tick, after the spawn is visible to entity trackers. */
    public static boolean tick(Mob mob) {
        if (mob.level().isClientSide || !mob.isAlive() || !pending(mob)) return false;
        var data = mob.getPersistentData();
        int remaining = data.getInt(TICKS);
        if (remaining <= 0) {
            RigAnimationController.endChoreographyPose(mob);
            mob.setNoAi(data.getBoolean(ORIGINAL_NO_AI));
            data.remove(TICKS);
            data.remove(ORIGINAL_NO_AI);
            if (!(mob instanceof HerobrineEntity)) releaseFacing(mob);
            return false;
        }
        if (!RigAnimationController.hasChoreographyPose(mob)) {
            RigAnimationController.beginChoreographyPose(mob, RigAnimationId.HEROBRINE_ANIMATE, remaining);
        }
        if (mob instanceof HerobrineMob vessel && remaining == duration() - CLONE_VOICE_DELAY_TICKS) {
            vessel.playSound(HerobrineVesselsModSounds.HEROBRINE_CLONE_SAY_ON_SPAWN.get(), .5F, 1.0F);
        }
        mob.setNoAi(true);
        mob.setDeltaMovement(Vec3.ZERO);
        data.putInt(TICKS, remaining - 1);
        return true;
    }
}
