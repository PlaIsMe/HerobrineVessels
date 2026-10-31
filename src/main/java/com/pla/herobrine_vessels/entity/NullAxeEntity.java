package com.pla.herobrine_vessels.entity;

import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;

import com.pla.herobrine_vessels.clazz.NullWeapon;
import com.pla.annoyinglib.init.AnnoyingLibModEntities;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PlayMessages.SpawnEntity;

public class NullAxeEntity extends NullWeapon {
    public NullAxeEntity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.NULL_AXE.get(), level);
    }

    public NullAxeEntity(EntityType<NullAxeEntity> entitytype, Level level) {
        super(entitytype, level);
        this.setWeapon("axe");
    }

    public static Builder createAttributes() {
        return NullWeapon.createAttributes();
    }
}
