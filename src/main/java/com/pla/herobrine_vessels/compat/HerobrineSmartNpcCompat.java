package com.pla.herobrine_vessels.compat;

import com.pla.herobrine_vessels.entity.HerobrineGregEntity;
import com.pla.herobrine_vessels.entity.LowHerobrineCloneEntity;
import com.pla.smart_npc.entity.PlayerNpcEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;

public final class HerobrineSmartNpcCompat {
    private HerobrineSmartNpcCompat() {}

    public static void gregAvoid(HerobrineGregEntity self) {
        self.goalSelector.addGoal(2, new AvoidEntityGoal<>(self, PlayerNpcEntity.class, 12.0F, 1.0D, 1.35D));
    }

    public static void copyPlayerNpcIdentity(Entity entity, LowHerobrineCloneEntity lowHerobrineCloneEntity) {
        if (!(entity instanceof PlayerNpcEntity playerNpcEntity)) return;

        String username = playerNpcEntity.getUsername().getCombinedNames();
        if (username != null && !username.isBlank()) lowHerobrineCloneEntity.setUsername(username);
        var profile = playerNpcEntity.getProfile();
        if (profile != null) lowHerobrineCloneEntity.setProfile(profile);
    }
}
