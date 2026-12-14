package com.futureold.mixins.early;

import net.minecraft.block.BlockSnow;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.4's SnowLayerBlock.canSurvive: a snow layer stands on packed ice (cannot_support_snow_layer is ice and the barrier
 * now); 1.7.10 refused ice and packed ice. Snowfall asks the same (World.func_147478_e).
 */
@Mixin(BlockSnow.class)
public abstract class MixinBlockSnow {

    @Inject(method = "canPlaceBlockAt", at = @At("HEAD"), cancellable = true)
    private void futureold$packedIce(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (world.getBlock(x, y - 1, z) == Blocks.packed_ice) {
            cir.setReturnValue(true);
        }
    }
}
