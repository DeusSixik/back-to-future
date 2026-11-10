package com.futureold.mixins.early;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCactus;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.futureold.block.ModBlocks;

/**
 * CactusBlock.randomTick: a cactus of age 8 under air may grow a cactus flower on top (a chance of 0.1, 0.25 on a
 * cactus 3 high) instead of growing on; a 3-high cactus keeps aging to 15 and stops. Otherwise vanilla's growth.
 */
@Mixin(BlockCactus.class)
public abstract class MixinBlockCactus {

    @Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
    private void futureold$flower(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        Block self = (Block) (Object) this;
        Block flower = ModBlocks.get("cactus_flower");
        if (flower == null) {
            return;
        }
        ci.cancel();
        if (!world.isAirBlock(x, y + 1, z)) {
            return;
        }
        int height = 1;
        int age = world.getBlockMetadata(x, y, z);
        while (world.getBlock(x, y - height, z) == self) {
            if (++height == 3 && age == 15) {
                return;
            }
        }
        if (age == 8 && self.canBlockStay(world, x, y + 1, z)) {
            if (random.nextDouble() <= (height >= 3 ? 0.25D : 0.1D)) {
                world.setBlock(x, y + 1, z, flower, ModBlocks.metaOf("cactus_flower"), 3);
            }
        } else if (age == 15 && height < 3) {
            world.setBlock(x, y + 1, z, self);
            world.setBlockMetadataWithNotify(x, y, z, 0, 4);
            self.onNeighborBlockChange(world, x, y + 1, z, self);
        }
        if (age < 15) {
            world.setBlockMetadataWithNotify(x, y, z, age + 1, 4);
        }
    }
}
