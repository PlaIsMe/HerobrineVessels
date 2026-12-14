package com.pla.herobrine_vessels.util;

import com.pla.annoyinglib.bossbar.BossBarHead;
import com.pla.annoyinglib.bossbar.BossBarStyle;
import com.pla.annoyinglib.bossbar.StyledBossBar;
import com.pla.herobrine_vessels.HerobrineVessels;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/** Herobrine artwork and labels; shared rendering/synchronization live entirely in AnnoyingLib. */
public final class HerobrineBossBars {
    private static final BossBarHead GOD_HEAD = skinHead("transporter_herobrine", 256);
    private static final BossBarHead ELITE_HEAD = skinHead("elite_herobrine", 512);

    public static final BossBarStyle INVASION = style(0x8D24D8, 0, GOD_HEAD);
    public static final BossBarStyle ARRIVAL = style(0xE52935, 0, GOD_HEAD);
    public static final BossBarStyle BATTLE = style(0xE52935, 7, GOD_HEAD);
    public static final BossBarStyle REALM_TIMER = style(0x3EA945, 0, null);

    public static final BossBarStyle NULL = style(0xA7A2BD, 0, skinHead("null", 64));
    public static final BossBarStyle AEGIS = style(0x498EAA, 0, ELITE_HEAD);
    public static final BossBarStyle SWORDSMAN = style(0xDCAB3F, 0, ELITE_HEAD);
    public static final BossBarStyle SLEDGEHAMMER = style(0xB47052, 0, ELITE_HEAD);
    public static final BossBarStyle SHADOW = style(0x8061BB, 0, skinHead("dark_shadow_herobrine", 256));
    public static final BossBarStyle GLAIVE = style(0x55AAA0, 0, ELITE_HEAD);
    public static final BossBarStyle REAPER = style(0xAB56B7, 0, ELITE_HEAD);

    private static final Set<BossBarStyle> ELITE_HEALTH_STYLES = Set.of(NULL, AEGIS, SWORDSMAN, SLEDGEHAMMER, SHADOW, GLAIVE, REAPER);

    private HerobrineBossBars() {}

    public static boolean isEliteHealthStyle(@Nullable BossBarStyle style) {
        return style != null && ELITE_HEALTH_STYLES.contains(style);
    }

    private static BossBarHead skinHead(String skin, int skinSize) {
        int face = skinSize / 8;
        return new BossBarHead(texture("entities/" + skin), face, face, face, face, skinSize, skinSize);
    }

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

    private static BossBarStyle style(int color, int phases, @Nullable BossBarHead head) {
        var builder = BossBarStyle.builder(color).phases(phases).compact(head == null)
                .textures(texture("block/obsidian"), texture("block/crying_obsidian"), texture("block/shadow_obsidian"));
        if (head != null) builder.head(head);
        return builder.build();
    }

    private static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/" + path + ".png");
    }
}
