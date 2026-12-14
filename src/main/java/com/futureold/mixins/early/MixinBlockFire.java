package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.block.BlockSoulFire;
import com.futureold.block.ModBlocks;

/**
 * BaseFireBlock.getState: fire put on soul sand or soul soil (by any means) is soul fire (block/BlockSoulFire). Fire
 * losing its support is destroyed (26.4's updateShape to air: destroyBlock), heard as its sound type's breaking,
 * block.fire.extinguish (ModSounds.applyVanilla), without particles (noTerrainParticles: client/MixinBlockFireParticles).
 */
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

    @Redirect(
        method = "onNeighborBlockChange",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockToAir(III)Z"))
    private boolean futureold$destroy(World world, int x, int y, int z) {
        return world.func_147480_a(x, y, z, false);
    }
}
