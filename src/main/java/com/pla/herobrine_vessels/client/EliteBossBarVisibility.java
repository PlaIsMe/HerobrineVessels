package com.pla.herobrine_vessels.client;

import com.pla.annoyinglib.client.gui.StyledBossBarOverlay;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.config.HerobrineVesselsClientConfig;
import com.pla.herobrine_vessels.util.HerobrineBossBars;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class EliteBossBarVisibility {
    private EliteBossBarVisibility() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hideEliteBars(CustomizeGuiOverlayEvent.BossEventProgress event) {
        if (HerobrineVesselsClientConfig.HIDE_ELITE_BOSS_BARS.get()
                && HerobrineBossBars.isEliteHealthStyle(StyledBossBarOverlay.getStyle(event.getBossEvent().getId()))) {
            event.setCanceled(true);
            event.setIncrement(0);
        }
    }
}
