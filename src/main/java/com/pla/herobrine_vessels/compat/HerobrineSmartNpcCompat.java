package com.pla.herobrine_vessels.compat;

import com.pla.annoyinglib.compat.SmartNpc;
import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import com.pla.herobrine_vessels.entity.LowHerobrineCloneEntity;
import net.minecraft.world.entity.Entity;

public final class HerobrineSmartNpcCompat {
    private HerobrineSmartNpcCompat() {}

    public static void gregAvoid(HerobrineGregEntity self) {
        SmartNpc.gregAvoid(self);
    }

    public static void copyPlayerNpcIdentity(Entity entity, LowHerobrineCloneEntity clone) {
        SmartNpc.copyPlayerNpcIdentity(entity, clone);
    }
}
