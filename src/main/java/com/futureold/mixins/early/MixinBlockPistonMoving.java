package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonMoving;
import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A moving block collides with its own shape: vanilla takes the moved block's box as its bounds were last set (by any
 * other block of its kind), so a moving slab could stand anywhere in its place and what stood on it fell through.
 * Its bounds are first set from its meta (the moving block's), as the block itself does before colliding.
 */
@Mixin(BlockPistonMoving.class)
public abstract class MixinBlockPistonMoving {

    @Inject(method = "func_149964_a", at = @At("HEAD"))
    private void futureold$bounds(World world, int x, int y, int z, Block moved, float progress, int side,
        CallbackInfoReturnable<AxisAlignedBB> cir) {
        if (moved != null && moved != (Object) this && moved.getMaterial() != Material.air) {
            moved.setBlockBoundsBasedOnState(world, x, y, z);
        }
    }
}
