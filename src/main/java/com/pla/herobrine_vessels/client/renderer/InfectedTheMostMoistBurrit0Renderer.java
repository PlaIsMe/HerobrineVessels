package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.annoyinglib.client.speech.RigTalkingMouthLayer;
import com.pla.herobrine_vessels.entity.InfectedTheMostMoistBurrit0Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class InfectedTheMostMoistBurrit0Renderer extends RigMobRenderer<InfectedTheMostMoistBurrit0Entity> {
    private static final RigTalkingMouthLayer.Profile THE_MOSTMOISTBURRIT0_MOUTH =
            new RigTalkingMouthLayer.Profile(0, -1.375F, -4.02F, 3.1F, 1.45F,
                    0x291521, 0xD8D3CE, 0x80405A);

    public InfectedTheMostMoistBurrit0Renderer(Context context) {
        super(context);
        addLayer(new RigTalkingMouthLayer<>(this, THE_MOSTMOISTBURRIT0_MOUTH));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull InfectedTheMostMoistBurrit0Entity infectedTheMostMoistBurrit0Entity) {
        if (infectedTheMostMoistBurrit0Entity.isDeadOrDying()) {
            return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/infected_themostmoistburrit0.png");
        } else {
            return ResourceLocation.fromNamespaceAndPath(HerobrineVessels.MOD_ID, "textures/entities/infected_themostmoistburrit0.png");
        }
    }
}
