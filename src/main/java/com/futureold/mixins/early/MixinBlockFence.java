package com.futureold.mixins.early;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.Fences;

/** Every fence joins as in 26.3 ({@link Fences}); the methods that ask tell it where the fence is. */
@Mixin(BlockFence.class)
public abstract class MixinBlockFence {

    @Inject(method = "canConnectFenceTo", at = @At("HEAD"), cancellable = true)
    private void futureold$connects(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Fences.connects((Block) (Object) this, world, x, y, z));
    }

    @Inject(method = "setBlockBoundsBasedOnState", at = @At("HEAD"))
    private void futureold$boundsStart(IBlockAccess world, int x, int y, int z, CallbackInfo ci) {
        Fences.at(x, y, z);
    }

    @Inject(method = "setBlockBoundsBasedOnState", at = @At("RETURN"))
    private void futureold$boundsEnd(IBlockAccess world, int x, int y, int z, CallbackInfo ci) {
        Fences.done();
    }

    @Inject(method = "addCollisionBoxesToList", at = @At("HEAD"))
    private void futureold$boxesStart(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list,
        Entity entity, CallbackInfo ci) {
        Fences.at(x, y, z);
    }

    @Inject(method = "addCollisionBoxesToList", at = @At("RETURN"))
    private void futureold$boxesEnd(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list,
        Entity entity, CallbackInfo ci) {
        Fences.done();
    }
}
