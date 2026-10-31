package com.pla.herobrine_vessels.client.renderer;

import com.pla.herobrine_vessels.HerobrineVessels;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.clazz.RigMobRenderer;
import com.pla.herobrine_vessels.entity.InfectedTheMostMoistBurrit0Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class InfectedTheMostMoistBurrit0Renderer extends RigMobRenderer<InfectedTheMostMoistBurrit0Entity> {

    public InfectedTheMostMoistBurrit0Renderer(Context context) {
        super(context);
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
