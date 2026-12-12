package com.futureold.mixins.early;

import net.minecraft.entity.EntityLiving;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** EntityLiving.canDespawn: 26.3's Mob.removeWhenFarAway, which natural spawning asks (entity/spawn/NaturalSpawner26). */
@Mixin(EntityLiving.class)
public interface AccessorEntityLiving {

    @Invoker("canDespawn")
    boolean futureold$canDespawn();
}
