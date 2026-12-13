package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStem;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A pumpkin stem grows 26.3's uncarved pumpkin (1.7.10's faceless meta 4), not a carved one facing south. */
@Mixin(BlockStem.class)
public abstract class MixinBlockStemPumpkin {

    @Redirect(
        method = "updateTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;)Z"))
    private boolean futureold$uncarved(World world, int x, int y, int z, Block block) {
        return block == Blocks.pumpkin ? world.setBlock(x, y, z, block, 4, 3) : world.setBlock(x, y, z, block);
    }
}
