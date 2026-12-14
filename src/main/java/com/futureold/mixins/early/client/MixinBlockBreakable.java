package com.futureold.mixins.early.client;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBreakable;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.BlockBrittleIce;
import com.futureold.block.BlockFrostedIce;

/**
 * 26.4's IceBlock.skipRendering for 1.7.10's ice: no face against face_occluding_ice_blocks (ice, brittle ice, frosted
 * ice). Ice against ice 1.7.10 already hides (BlockBreakable); brittle and frosted ice are the mod's.
 */
@Mixin(BlockBreakable.class)
public abstract class MixinBlockBreakable {

    @Inject(method = "shouldSideBeRendered", at = @At("HEAD"), cancellable = true)
    private void futureold$iceFaces(IBlockAccess world, int x, int y, int z, int side,
        CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == Blocks.ice) {
            Block b = world.getBlock(x, y, z);
            if (b instanceof BlockBrittleIce || b instanceof BlockFrostedIce) {
                cir.setReturnValue(false);
            }
        }
    }
}
