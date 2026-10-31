package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockWall;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.Fences;

/** Every wall joins as in 26.3 ({@link Fences#wallConnects}); the methods that ask tell it where the wall is. */
@Mixin(BlockWall.class)
public abstract class MixinBlockWall {

    @Inject(method = "canConnectWallTo", at = @At("HEAD"), cancellable = true)
    private void futureold$connects(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Fences.wallConnects((Block) (Object) this, world, x, y, z));
    }

    @Inject(method = "setBlockBoundsBasedOnState", at = @At("HEAD"))
    private void futureold$boundsStart(IBlockAccess world, int x, int y, int z, CallbackInfo ci) {
        Fences.at(x, y, z);
    }

    @Inject(method = "setBlockBoundsBasedOnState", at = @At("RETURN"))
    private void futureold$boundsEnd(IBlockAccess world, int x, int y, int z, CallbackInfo ci) {
        Fences.done();
    }

    @Inject(method = "getCollisionBoundingBoxFromPool", at = @At("HEAD"))
    private void futureold$boxStart(World world, int x, int y, int z, CallbackInfoReturnable<AxisAlignedBB> cir) {
        Fences.at(x, y, z);
    }

    @Inject(method = "getCollisionBoundingBoxFromPool", at = @At("RETURN"))
    private void futureold$boxEnd(World world, int x, int y, int z, CallbackInfoReturnable<AxisAlignedBB> cir) {
        Fences.done();
    }
}
