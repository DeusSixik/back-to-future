package com.futureold.mixins.early;

import net.minecraft.block.BlockFenceGate;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fence gates need nothing under them, as in 26.3 (1.7.10's want a solid block below): they go on any face, also on a
 * side, and stay. Vanilla's gates and the mod's (BlockModFenceGate is one).
 */
@Mixin(BlockFenceGate.class)
public abstract class MixinBlockFenceGate {

    @Inject(method = "canPlaceBlockAt", at = @At("HEAD"), cancellable = true)
    private void futureold$anywhere(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(
            world.getBlock(x, y, z)
                .isReplaceable(world, x, y, z));
    }
}
