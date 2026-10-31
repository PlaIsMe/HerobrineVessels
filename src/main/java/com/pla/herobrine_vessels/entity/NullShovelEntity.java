package com.pla.herobrine_vessels.entity;

import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;

import com.pla.herobrine_vessels.clazz.NullWeapon;
import com.pla.annoyinglib.init.AnnoyingLibModEntities;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PlayMessages.SpawnEntity;

public class NullShovelEntity extends NullWeapon {
    public NullShovelEntity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.NULL_SHOVEL.get(), level);
    }

    public NullShovelEntity(EntityType<NullShovelEntity> entitytype, Level level) {
        super(entitytype, level);
        this.setWeapon("shovel");
    }

    public static Builder createAttributes() {
        return NullWeapon.createAttributes();
    }
}
