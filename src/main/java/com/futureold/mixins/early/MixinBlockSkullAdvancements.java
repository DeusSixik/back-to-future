package com.futureold.mixins.early;

import net.minecraft.block.BlockSkull;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.advancement.Triggers;

/** summoned_entity (advancement/): the wither built, to the players within 50 of it. */
@Mixin(BlockSkull.class)
public abstract class MixinBlockSkullAdvancements {

    @Redirect(
        method = "func_149965_a",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean futureold$summoned(World world, Entity e) {
        boolean spawned = world.spawnEntityInWorld(e);
        if (!world.isRemote) {
            Triggers.summoned(e, 50.0);
        }
        return spawned;
    }
}
