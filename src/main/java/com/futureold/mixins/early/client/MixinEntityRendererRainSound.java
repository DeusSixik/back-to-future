package com.futureold.mixins.early.client;

import net.minecraft.client.renderer.EntityRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.futureold.FutureOld;

/**
 * ClientLevel.tickRainParticles: rain falling above a roofed player is 26.3's weather.rain.above (1.7.10 plays its rain
 * lower: 0.1 at pitch 0.5, as 26.3's above), the rest stays 1.7.10's rain (26.3's weather.rain, vanilla_pack).
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRendererRainSound {

    @ModifyArg(
        method = "addRainParticles",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/WorldClient;playSound(DDDLjava/lang/String;FFZ)V",
            ordinal = 0),
        index = 3)
    private String futureold$above(String sound) {
        return FutureOld.MOD_ID + ":weather.rain.above";
    }
}
