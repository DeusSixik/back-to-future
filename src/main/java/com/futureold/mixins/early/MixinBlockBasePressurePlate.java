package com.futureold.mixins.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBasePressurePlate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pressure plate items as 26.3's pressure_plate_up: a pixel high on the floor of their box (1.7.10's sat midway). */
@Mixin(BlockBasePressurePlate.class)
public abstract class MixinBlockBasePressurePlate {

    @Inject(method = "setBlockBoundsForItemRender", at = @At("HEAD"), cancellable = true)
    private void futureold$thin(CallbackInfo ci) {
        float p = 1.0F / 16;
        ((Block) (Object) this).setBlockBounds(p, 0.0F, p, 1.0F - p, p, 1.0F - p);
        ci.cancel();
    }
}
