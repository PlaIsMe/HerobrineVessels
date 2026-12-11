package com.pla.herobrine_vessels.init;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.renderer.ArmoredHerobrineRenderer;
import com.pla.herobrine_vessels.client.renderer.AvWardenRenderer;
import com.pla.herobrine_vessels.client.renderer.BlackHoleRenderer;
import com.pla.herobrine_vessels.client.renderer.HerobrineRenderer;
import com.pla.herobrine_vessels.client.renderer.GodHandObsidianRenderer;
import com.pla.herobrine_vessels.client.renderer.HerobrineWatcherRenderer;
import com.pla.herobrine_vessels.client.renderer.VesselColossusRenderer;
import com.pla.herobrine_vessels.client.renderer.VesselSpikeRenderer;
import com.pla.herobrine_vessels.client.renderer.DragonThunderRenderer;
import com.pla.herobrine_vessels.client.renderer.HerobrineMeteoriteRenderer;
import com.pla.herobrine_vessels.client.renderer.EliteHerobrineKnockedRenderer;
import com.pla.herobrine_vessels.client.renderer.EliteHerobrineRenderer;
import com.pla.herobrine_vessels.client.renderer.HerobrineCloneRenderer;
import com.pla.herobrine_vessels.client.renderer.HerobrineDragonRenderer;
import com.pla.herobrine_vessels.client.renderer.HerobrineGregRenderer;
import com.pla.herobrine_vessels.client.renderer.InfectedChrisRenderer;
import com.pla.herobrine_vessels.client.renderer.InfectedPlayerNpcRenderer;
import com.pla.herobrine_vessels.client.renderer.InfectedTheMostMoistBurrit0Renderer;
import com.pla.herobrine_vessels.client.renderer.LowHerobrineCloneRenderer;
import com.pla.herobrine_vessels.client.renderer.LowShadowHerobrineCloneRenderer;
import com.pla.herobrine_vessels.client.renderer.NullRenderer;
import com.pla.herobrine_vessels.client.renderer.NullSkeletonRenderer;
import com.pla.herobrine_vessels.client.renderer.NullWeaponRenderer;
import com.pla.herobrine_vessels.client.renderer.PortalEntityRenderer;
import com.pla.herobrine_vessels.client.renderer.ShadowHerobrineRenderer;
import com.pla.herobrine_vessels.client.renderer.SnakeBladeRenderer;
import com.pla.herobrine_vessels.client.renderer.TransporterHerobrineRenderer;
import com.pla.herobrine_vessels.client.renderer.VoidSlashRenderer;
import com.pla.herobrine_vessels.client.renderer.VoidSlashTerrainRenderer;

import com.pla.annoyinglib.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, bus = Bus.MOD, value = {Dist.CLIENT})
public class HerobrineVesselsModEntityRenderers {

    @SubscribeEvent
    public static void registerEntityRenderers(RegisterRenderers registerrenderers) {

        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.HEROBRINE.get(), HerobrineRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.BLACK_HOLE_DEBRIS.get(), com.pla.annoyinglib.client.renderer.BlockProjectileRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.GOD_HAND_OBSIDIAN.get(), GodHandObsidianRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.HEROBRINE_WATCHER.get(), HerobrineWatcherRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.VESSEL_COLOSSUS.get(), VesselColossusRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.VESSEL_SPIKE.get(), VesselSpikeRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.HEROBRINE_CLONE.get(), HerobrineCloneRenderer::new);

        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.SHADOW_HEROBRINE_CLONE.get(), ShadowHerobrineRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.TRANSPORTER_HEROBRINE_CLONE.get(), TransporterHerobrineRenderer::new);

        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.ENCHANTED_ENDER_PEARL_PROJECTILE.get(), ThrownItemRenderer::new);

        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.ENDER_AEGIS_PROJECTILE.get(), ThrownItemRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.VOID_SLASH.get(),VoidSlashRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.VOID_SLASH_TERRAIN.get(), VoidSlashTerrainRenderer::new);

        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.INFECTED_CHRIS.get(), InfectedChrisRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.HEROBRINE_7.get(), ShadowHerobrineRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.ARMORED_HEROBRINE.get(), ArmoredHerobrineRenderer::new);

        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.INFECTED_PLAYER_NPC.get(), InfectedPlayerNpcRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.INFECTED_THEMOSTMOISTBURRIT0.get(), InfectedTheMostMoistBurrit0Renderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.SHADOW_HEROBRINE.get(), ShadowHerobrineRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.GLAIVE_HEROBRINE.get(), EliteHerobrineRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.REAPER_HEROBRINE.get(), EliteHerobrineRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.PORTAL.get(), PortalEntityRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.SNAKE_BLADE.get(), SnakeBladeRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.SWORDSMAN_HEROBRINE.get(), EliteHerobrineRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.SLEDGEHAMMER_HEROBRINE.get(), EliteHerobrineRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.AEGIS_HEROBRINE.get(), EliteHerobrineRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.DRAGON_THUNDER.get(), DragonThunderRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.ELITE_HEROBRINE_KNOCKED.get(), EliteHerobrineKnockedRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.LOW_HEROBRINE_CLONE.get(), LowHerobrineCloneRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.LOW_SHADOW_HEROBRINE_CLONE.get(), LowShadowHerobrineCloneRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.NULL.get(), NullRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.NULL_SWORD.get(), NullWeaponRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.NULL_AXE.get(), NullWeaponRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.NULL_PICKAXE.get(), NullWeaponRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.NULL_SHOVEL.get(), NullWeaponRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.NULL_HOE.get(), NullWeaponRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.HEROBRINE_GREG.get(), HerobrineGregRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.AV_WARDEN.get(), AvWardenRenderer::new);

        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.HEROBRINE_DRAGON.get(), HerobrineDragonRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.HEROBRINE_METEORITE.get(), HerobrineMeteoriteRenderer::new);

        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.NULL_SKELETON.get(), NullSkeletonRenderer::new);
        registerrenderers.registerEntityRenderer(HerobrineVesselsModEntities.BLACK_HOLE.get(), BlackHoleRenderer::new);


    }
}
