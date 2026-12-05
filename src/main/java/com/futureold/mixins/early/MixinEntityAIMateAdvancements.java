package com.futureold.mixins.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.advancement.Triggers;

/** bred_animals (advancement/): the baby of 1.7.10's breeding goal. */
@Mixin(EntityAIMate.class)
public abstract class MixinEntityAIMateAdvancements {

    @Shadow
    private EntityAnimal theAnimal;

    @Shadow
    private EntityAnimal targetMate;

    @Redirect(
        method = "spawnBaby",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean futureold$bred(World world, Entity e) {
        boolean spawned = world.spawnEntityInWorld(e);
        if (e instanceof EntityAgeable) {
            Triggers.bred(this.theAnimal, this.targetMate, e);
        }
        return spawned;
    }
}
