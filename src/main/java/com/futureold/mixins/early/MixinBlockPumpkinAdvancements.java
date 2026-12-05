package com.futureold.mixins.early;

import net.minecraft.block.BlockPumpkin;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.futureold.advancement.Triggers;

/** summoned_entity (advancement/): a snow or iron golem built, to the players within 5 of it. */
@Mixin(BlockPumpkin.class)
public abstract class MixinBlockPumpkinAdvancements {

    @Redirect(
        method = "onBlockAdded",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean futureold$summoned(World world, Entity e) {
        boolean spawned = world.spawnEntityInWorld(e);
        if (!world.isRemote) {
            Triggers.summoned(e, 5.0);
        }
        return spawned;
    }
}
