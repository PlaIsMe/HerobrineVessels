package com.pla.herobrine_vessels.init;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.herobrine_vessels.HerobrineVessels;
import com.pla.herobrine_vessels.client.model.ModelAvWarden;
import com.pla.herobrine_vessels.client.model.ModelHerobrineMeteorite;
import com.pla.herobrine_vessels.client.model.ModelHerobrineDragon;
import com.pla.herobrine_vessels.client.model.ModelHerobrineObsidianDiamondChestplate;
import com.pla.herobrine_vessels.client.model.ModelHerobrineObsidianDiamondHelmet;
import com.pla.herobrine_vessels.client.model.ModelSnakeBlade;
import com.pla.herobrine_vessels.client.model.ModelSnakeBladeFragment;

import com.pla.annoyinglib.client.model.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = HerobrineVessels.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class HerobrineVesselsModModels {
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions registerlayerdefinitions) {

        registerlayerdefinitions.registerLayerDefinition(ModelHerobrineObsidianDiamondHelmet.LAYER_LOCATION, ModelHerobrineObsidianDiamondHelmet::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelHerobrineObsidianDiamondChestplate.LAYER_LOCATION, ModelHerobrineObsidianDiamondChestplate::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelSnakeBladeFragment.LAYER_LOCATION, ModelSnakeBladeFragment::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelSnakeBlade.LAYER_LOCATION, ModelSnakeBlade::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelAvWarden.LAYER_LOCATION, ModelAvWarden::createBodyLayer);

        registerlayerdefinitions.registerLayerDefinition(ModelHerobrineDragon.LAYER_LOCATION, ModelHerobrineDragon::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelHerobrineMeteorite.LAYER_LOCATION, ModelHerobrineMeteorite::createBodyLayer);

    }
}
