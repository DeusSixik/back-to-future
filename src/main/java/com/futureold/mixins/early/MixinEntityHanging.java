package com.futureold.mixins.early;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * HangingEntity.survives: only blocks in its place pop a frame or a painting (hasLevelCollision). 1.7.10 counted
 * entities' boxes too, so a boat beside it broke it.
 */
@Mixin(EntityHanging.class)
public abstract class MixinEntityHanging {

    @Redirect(
        method = "onValidSurface",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getCollidingBoundingBoxes(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"))
    private List<AxisAlignedBB> futureold$blocksOnly(World world, Entity self, AxisAlignedBB box) {
        return world.func_147461_a(box);
    }
}
