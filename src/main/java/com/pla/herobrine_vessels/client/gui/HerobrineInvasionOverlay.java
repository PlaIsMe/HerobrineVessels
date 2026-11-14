package com.pla.herobrine_vessels.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.pla.herobrine_vessels.HerobrineVessels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Custom skin for the server-owned invasion timer; vanilla handles tracking and removal. */
@Mod.EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class HerobrineInvasionOverlay {
    private static final String EVENT_KEY = "event.herobrine_vessels.invasion";
    private static final ResourceLocation OBSIDIAN = texture("block/obsidian");
    private static final ResourceLocation SHADOW_OBSIDIAN = texture("block/shadow_obsidian");
    private static final ResourceLocation CRYING_OBSIDIAN = texture("block/crying_obsidian");
    private static final ResourceLocation HEROBRINE = texture("entities/transporter_herobrine");
    private static final int WIDTH = 220;
    private static final int HEIGHT = 34;

    private HerobrineInvasionOverlay() {}

    @SubscribeEvent
    public static void render(CustomizeGuiOverlayEvent.BossEventProgress event) {
        if (!(event.getBossEvent().getName().getContents() instanceof TranslatableContents name)
                || !EVENT_KEY.equals(name.getKey()) && !"event.herobrine_vessels.god".equals(name.getKey())) return;
        boolean god = "event.herobrine_vessels.god".equals(name.getKey());

        event.setCanceled(true);
        GuiGraphics graphics = event.getGuiGraphics();
        Minecraft minecraft = Minecraft.getInstance();
        float scale = Math.min(1.0F, (event.getWindow().getGuiScaledWidth() - 16.0F) / WIDTH);
        scale = Math.max(0.1F, scale);
        int top = event.getY() - 9;
        float left = (event.getWindow().getGuiScaledWidth() - WIDTH * scale) / 2.0F;
        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0);
        graphics.pose().scale(scale, scale, 1.0F);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        drawFrame(graphics, god);

        // Three solid pixel rows keep the timer crisp. Progress is time, never health.
        int trackLeft = 12;
        int trackTop = 14;
        int trackWidth = WIDTH - 24;
        int fill = Mth.ceil(trackWidth * Mth.clamp(event.getBossEvent().getProgress(), 0.0F, 1.0F));
        graphics.fill(trackLeft, trackTop, trackLeft + trackWidth, trackTop + 3, 0xFF160F24);
        if (fill > 0) {
            graphics.fill(trackLeft, trackTop, trackLeft + fill, trackTop + 1, god ? 0xFFFFA090 : 0xFFC888FF);
            graphics.fill(trackLeft, trackTop + 1, trackLeft + fill, trackTop + 2, god ? 0xFFE52935 : 0xFF8D24D8);
            graphics.fill(trackLeft, trackTop + 2, trackLeft + fill, trackTop + 3, god ? 0xFF810F20 : 0xFF4D147C);
        }
        drawPortrait(graphics);

        Object[] args = name.getArgs();
        Object count = args.length > 0 ? args[0] : 0;
        Component title = Component.translatable(god ? "event.herobrine_vessels.god.title" : "event.herobrine_vessels.invasion.title");
        Component remaining = Component.translatable(god ? "event.herobrine_vessels.god.remaining" : "event.herobrine_vessels.invasion.remaining", count);
        graphics.drawCenteredString(minecraft.font, title, WIDTH / 2, 0, god ? 0xFFB6AE : 0xEADFF4);
        graphics.drawCenteredString(minecraft.font, remaining, WIDTH / 2, 23, god ? 0xFF6868 : 0xBEA5CE);
        graphics.pose().popPose();
        RenderSystem.disableBlend();
        // Reserve the complete decoration and text so subsequent vanilla/custom bosses do not overlap it.
        event.setIncrement(Mth.ceil(HEIGHT * scale));
    }

    private static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/" + path + ".png");
    }

    /** Uses the actual 16px block textures and skin, so resource packs also reskin the event. */
    private static void drawFrame(GuiGraphics graphics, boolean god) {
        // A thin obsidian rail, restrained purple seams and small stepped end caps.
        graphics.fill(8, 11, WIDTH - 8, 20, 0xFF08070C);
        tiles(graphics, OBSIDIAN, 9, 12, WIDTH - 18, 7);
        graphics.fill(12, 12, WIDTH - 12, 13, god ? 0xFF813338 : 0xFF563568);
        graphics.fill(12, 18, WIDTH - 12, 19, god ? 0xFF4C1820 : 0xFF34213E);
        graphics.fill(11, 13, WIDTH - 11, 18, 0xFF08070C);
        drawEndCap(graphics, 0);
        drawEndCap(graphics, WIDTH - 12);
    }

    private static void drawEndCap(GuiGraphics graphics, int x) {
        graphics.fill(x + 3, 11, x + 9, 20, 0xFF08070C);
        graphics.fill(x + 1, 13, x + 11, 18, 0xFF08070C);
        tiles(graphics, OBSIDIAN, x + 3, 12, 6, 7);
        tiles(graphics, CRYING_OBSIDIAN, x + 2, 14, 8, 3);
        tiles(graphics, SHADOW_OBSIDIAN, x + 5, 12, 2, 1);
    }

    private static void drawPortrait(GuiGraphics graphics) {
        int center = WIDTH / 2;
        graphics.fill(center - 6, 9, center + 6, 22, 0xFF08070C);
        tiles(graphics, OBSIDIAN, center - 5, 10, 10, 11);
        graphics.blit(HEROBRINE, center - 4, 11, 8, 8, 32.0F, 32.0F, 32, 32, 256, 256);
        tiles(graphics, CRYING_OBSIDIAN, center - 4, 20, 8, 1);
    }

    private static void tiles(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        for (int dy = 0; dy < height; dy += 16) {
            for (int dx = 0; dx < width; dx += 16) {
                int w = Math.min(16, width - dx);
                int h = Math.min(16, height - dy);
                graphics.blit(texture, x + dx, y + dy, w, h, 0.0F, 0.0F, w, h, 16, 16);
            }
        }
    }
}
