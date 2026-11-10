package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.block.BlockSoulFire;
import com.futureold.block.ModBlocks;

/** BaseFireBlock.getState: fire put on soul sand or soul soil (by any means) is soul fire (block/BlockSoulFire). */
@Mixin(BlockFire.class)
public abstract class MixinBlockFire {

    @Inject(method = "onBlockAdded", at = @At("HEAD"), cancellable = true)
    private void futureold$soulFire(World world, int x, int y, int z, CallbackInfo ci) {
        Block soul = ModBlocks.get("soul_fire");
        if ((Object) this == Blocks.fire && soul != null && BlockSoulFire.base(world, x, y - 1, z)) {
            world.setBlock(x, y, z, soul, 0, 3);
            ci.cancel();
        }
    }
}
