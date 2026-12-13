package com.futureold.mixins.early;

import net.minecraft.block.BlockRedstoneComparator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.FutureOld;

/** ComparatorBlock.useWithoutItem: 26.3's comparator click (1.7.10's random.click), at the same volume and pitch. */
@Mixin(BlockRedstoneComparator.class)
public abstract class MixinBlockRedstoneComparatorSounds {

    @ModifyArg(
        method = "onBlockActivated",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V"),
        index = 3)
    private String futureold$click(String sound) {
        return FutureOld.MOD_ID + ":block.comparator.click";
    }
}
