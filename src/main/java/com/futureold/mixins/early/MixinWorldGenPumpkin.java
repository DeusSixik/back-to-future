package com.futureold.mixins.early;

import net.minecraft.world.gen.feature.WorldGenPumpkin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 1.7.10's pumpkin patches grow 26.3's uncarved pumpkins (the faceless meta 4), as 26.3's patch_pumpkin. */
@Mixin(WorldGenPumpkin.class)
public abstract class MixinWorldGenPumpkin {

    @ModifyArg(
        method = "generate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;II)Z"),
        index = 4)
    private int futureold$uncarved(int meta) {
        return 4;
    }
}
