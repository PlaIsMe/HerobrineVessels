package com.pla.herobrine_vessels.util;

import com.pla.annoyinglib.bossbar.BossBarHead;
import com.pla.annoyinglib.bossbar.BossBarStyle;
import com.pla.annoyinglib.bossbar.StyledBossBar;
import com.pla.herobrine_vessels.HerobrineVessels;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Herobrine artwork and labels; shared rendering/synchronization live entirely in AnnoyingLib. */
public final class HerobrineBossBars {
    public static final BossBarStyle INVASION = style(0x8D24D8, 0, true);
    public static final BossBarStyle ARRIVAL = style(0xE52935, 0, true);
    public static final BossBarStyle BATTLE = style(0xE52935, 7, true);
    public static final BossBarStyle REALM_TIMER = style(0x3EA945, 0, false);

    private HerobrineBossBars() {}

    public static StyledBossBar invasion() {
        StyledBossBar bar = new StyledBossBar(Component.translatable("event.herobrine_vessels.invasion.title"),
                StyledBossBar.Mode.TIMER, INVASION);
        bar.setSubtitle(Component.translatable("event.herobrine_vessels.invasion.remaining", 0));
        return bar;
    }

    public static StyledBossBar god() {
        return new StyledBossBar(Component.translatable("event.herobrine_vessels.god.title"), StyledBossBar.Mode.TIMER, ARRIVAL);
    }

    public static StyledBossBar realmTimer(Component title) {
        return new StyledBossBar(title, StyledBossBar.Mode.TIMER, REALM_TIMER);
    }

    private static BossBarStyle style(int color, int phases, boolean head) {
        var builder = BossBarStyle.builder(color).phases(phases).compact(!head)
                .textures(texture("block/obsidian"), texture("block/crying_obsidian"), texture("block/shadow_obsidian"));
        if (head) builder.head(new BossBarHead(texture("entities/transporter_herobrine"), 32, 32, 32, 32, 256, 256));
        return builder.build();
    }

    private static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/" + path + ".png");
    }
}
