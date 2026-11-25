package com.pla.herobrine_vessels.entity;

import com.pla.annoyinglib.entity.BlockProjectileEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A rendered fragment of terrain. Its flight cannot place a block or drop loot. */
public final class BlackHoleDebrisEntity extends BlockProjectileEntity {
    public BlackHoleDebrisEntity(EntityType<? extends BlackHoleDebrisEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override public void tick() {
        baseTick();
        if (!(level() instanceof ServerLevel)) return;
        if (!(getOwner() instanceof BlackHoleEntity hole) || hole.isRemoved() || tickCount > 80) { discard(); return; }
        Vec3 delta = hole.position().subtract(position());
        if (delta.lengthSqr() < .25) { discard(); return; }
        Vec3 motion = delta.normalize().scale(Math.min(delta.length(), .25 + tickCount * .055));
        setDeltaMovement(motion);
        setPos(position().add(motion));
    }
}
