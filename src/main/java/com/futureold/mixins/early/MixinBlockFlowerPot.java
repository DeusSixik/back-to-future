package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFlowerPot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.block.BlockModPlant;

/** Vanilla's flower pot takes the mod's flowers 26.3 pots (its potted_<flower>: the golden dandelion). */
@Mixin(BlockFlowerPot.class)
public abstract class MixinBlockFlowerPot {

    @Inject(method = "func_149928_a", at = @At("HEAD"), cancellable = true)
    private void futureold$modFlower(Block block, int meta, CallbackInfoReturnable<Boolean> cir) {
        if (BlockModPlant.pottable(block, meta)) {
            cir.setReturnValue(true);
        }
    }
}
