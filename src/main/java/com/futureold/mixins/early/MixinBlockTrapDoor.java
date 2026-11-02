package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla's trapdoor item lies at the bottom, as 26.3's (1.7.10 draws it across the middle). */
@Mixin(BlockTrapDoor.class)
public abstract class MixinBlockTrapDoor {

    @Inject(method = "setBlockBoundsForItemRender", at = @At("HEAD"), cancellable = true)
    private void futureold$bottom(CallbackInfo ci) {
        ((Block) (Object) this).setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.1875F, 1.0F);
        ci.cancel();
    }
}
