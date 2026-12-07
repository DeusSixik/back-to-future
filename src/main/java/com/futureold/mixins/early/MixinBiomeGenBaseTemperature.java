package com.futureold.mixins.early;

import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.futureold.worldgen.platform.LegacyBiome;

/**
 * 26.3's biomes keep 26.3's temperature at a block (rain or snow, ice, the snow line 17 above the sea, the frozen
 * oceans' warmer patches): getFloatTemperature is final in 1.7.10 (worldgen/platform/LegacyBiome).
 */
@Mixin(BiomeGenBase.class)
public abstract class MixinBiomeGenBaseTemperature {

    @Inject(method = "getFloatTemperature", at = @At("HEAD"), cancellable = true)
    private void futureold$temperature26(int x, int y, int z, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof LegacyBiome) {
            cir.setReturnValue(((LegacyBiome) (Object) this).temperatureAt(x, y, z));
        }
    }
}
