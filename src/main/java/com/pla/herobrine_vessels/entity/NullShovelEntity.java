package com.pla.herobrine_vessels.entity;


import com.pla.herobrine_vessels.clazz.NullWeapon;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.level.Level;

public class NullShovelEntity extends NullWeapon {


    public NullShovelEntity(EntityType<NullShovelEntity> entitytype, Level level) {
        super(entitytype, level);
        this.setWeapon("shovel");
    }

    public static Builder createAttributes() {
        return NullWeapon.createAttributes();
    }
}
