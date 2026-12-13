package com.futureold.mixins.early;

import net.minecraft.block.BlockLiquid;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.FutureOld;

/**
 * Lava meeting water (LiquidBlock.fizz, level event 1501): 26.3's lava extinguish, not 1.7.10's random.fizz (which is
 * 26.3's fire extinguish), at the same volume and pitch.
 */
@Mixin(BlockLiquid.class)
public abstract class MixinBlockLiquidSounds {

    @ModifyArg(
        method = "func_149799_m",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V"),
        index = 3)
    private String futureold$extinguish(String sound) {
        return FutureOld.MOD_ID + ":block.lava.extinguish";
    }
}
