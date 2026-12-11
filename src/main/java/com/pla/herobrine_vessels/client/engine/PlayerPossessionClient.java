package com.pla.herobrine_vessels.client.engine;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.neoforge.network.PacketDistributor;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.network.ServerboundReleasePossession;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.bus.api.SubscribeEvent;

/** Rebindable possession release control, with its current key shown in the HUD. */
@EventBusSubscriber(modid=HerobrineVessels.MOD_ID,value=Dist.CLIENT)
public final class PlayerPossessionClient {
    private static int vesselId=-1;
    public static final KeyMapping RELEASE = new KeyMapping("key.herobrine_vessels.release_possession",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.herobrine_vessels");
    private PlayerPossessionClient() {}
    public static void setVessel(int id) { vesselId=id; }
    public static boolean active() { return vesselId>=0; }
    public static boolean watching(int id) { return active() && vesselId == id; }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {

        Minecraft mc = Minecraft.getInstance();
        while (RELEASE.consumeClick()) {
            if (active() && mc.screen == null && mc.player != null && !mc.player.isDeadOrDying())
                PacketDistributor.sendToServer(new ServerboundReleasePossession());
        }
    }

    @SubscribeEvent public static void hud(RenderGuiEvent.Post event) {
        Minecraft mc=Minecraft.getInstance();
        if(!active() || mc.player==null || mc.player.isDeadOrDying()) return;
        event.getGuiGraphics().drawCenteredString(mc.font,Component.translatable("gui.herobrine_vessels.possession_hint", RELEASE.getTranslatedKeyMessage()),
                mc.getWindow().getGuiScaledWidth()/2,mc.getWindow().getGuiScaledHeight()-55,0xD7ACFF);
    }

    @SubscribeEvent public static void mount(EntityMountEvent event) {
        Minecraft mc=Minecraft.getInstance();
        if(event.getLevel().isClientSide && active() && event.isDismounting() && event.getEntityMounting()==mc.player
                && mc.player!=null && !mc.player.isCreative() && event.getEntityBeingMounted().isAlive()) event.setCanceled(true);
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { vesselId=-1; }

    @EventBusSubscriber(modid=HerobrineVessels.MOD_ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void keys(RegisterKeyMappingsEvent event) { event.register(RELEASE); }
    }
}
