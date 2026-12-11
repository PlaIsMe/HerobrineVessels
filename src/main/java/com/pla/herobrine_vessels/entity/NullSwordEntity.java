package com.pla.herobrine_vessels.entity;


import com.pla.herobrine_vessels.clazz.NullWeapon;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.level.Level;

public class NullSwordEntity extends NullWeapon {


    public NullSwordEntity(EntityType<NullSwordEntity> entitytype, Level level) {
        super(entitytype, level);
        this.setWeapon("sword");
    }

    public static Builder createAttributes() {
        return NullWeapon.createAttributes();
    }
}
