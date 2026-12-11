package com.pla.herobrine_vessels.entity;


import com.pla.herobrine_vessels.clazz.NullWeapon;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.level.Level;

public class NullPickaxeEntity extends NullWeapon {


    public NullPickaxeEntity(EntityType<NullPickaxeEntity> entitytype, Level level) {
        super(entitytype, level);
        this.setWeapon("pickaxe");
    }

    public static Builder createAttributes() {
        return NullWeapon.createAttributes();
    }
}
