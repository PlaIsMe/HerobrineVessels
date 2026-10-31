package com.pla.herobrine_vessels.entity;

import com.pla.herobrine_vessels.init.HerobrineVesselsModEntities;

import com.pla.herobrine_vessels.clazz.NullWeapon;
import com.pla.annoyinglib.init.AnnoyingLibModEntities;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PlayMessages.SpawnEntity;

public class NullPickaxeEntity extends NullWeapon {
    public NullPickaxeEntity(SpawnEntity spawnEntity, Level level) {
        this(HerobrineVesselsModEntities.NULL_PICKAXE.get(), level);
    }

    public NullPickaxeEntity(EntityType<NullPickaxeEntity> entitytype, Level level) {
        super(entitytype, level);
        this.setWeapon("pickaxe");
    }

    public static Builder createAttributes() {
        return NullWeapon.createAttributes();
    }
}
