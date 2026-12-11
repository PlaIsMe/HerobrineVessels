package com.pla.herobrine_vessels.client.gui;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.network.ClientboundInvasionCountdown;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

/** Large vanilla-font digits, inspired by the Abyss countdown; no copied art or extra screen. */
@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, value = Dist.CLIENT)
public final class HerobrineInvasionCountdown {
    private static ClientboundInvasionCountdown countdown;
    private static ClientLevel level;
    private HerobrineInvasionCountdown() {}

    public static void receive(ClientboundInvasionCountdown message) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || !client.level.dimension().location().equals(message.dimension())) return;
        if (message.opensAt() < 0) CinematicCameraController.cancelForSubject(message.greg());
        if (message.opensAt() <= 0) {
            if (countdown != null && countdown.greg().equals(message.greg())) countdown = null;
            return;
        }
        level = client.level;
        countdown = message;
    }

    // Draw before the cinematic hides vanilla HUD, keeping the final '1' visible during camera approach.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void render(RenderGuiEvent.Pre event) {
        Minecraft client = Minecraft.getInstance();
        if (countdown == null) return;
        if (client.level != level || client.player == null) { countdown = null; return; }
        double ticks = countdown.opensAt() - level.getGameTime() - event.getPartialTick().getGameTimeDeltaPartialTick(false);
        int second = (int) Math.ceil(ticks / 20.0D);
        if (second <= 0) { countdown = null; return; }
        if (second > 5 || client.options.hideGui) return;
        var graphics = event.getGuiGraphics();
        float scale = 4.0F + 0.35F * (float) ((ticks % 20) / 20.0D);
        int x = graphics.guiWidth() / 2;
        int y = Math.max(36, graphics.guiHeight() / 4);
        int color = countdown.god() ? 0xFF6868 : 0xE0B5FF;
        graphics.drawCenteredString(client.font, Component.translatable(countdown.god()
                ? "event.herobrine_vessels.god_countdown" : "event.herobrine_vessels.invasion_countdown"), x, y - 18, color);
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.drawCenteredString(client.font, Integer.toString(second), 0, 0, color);
        graphics.pose().popPose();
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { countdown = null; level = null; }
}
