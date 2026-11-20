package com.futureold.mixins.early.client;

import net.minecraft.client.audio.SoundManager;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * In free flight on elytra the sound's listener turns with the frame, roll too (client/FreeFlight): vanilla's up is
 * always the level one, so upside down left and right were swapped.
 */
@Mixin(SoundManager.class)
public abstract class MixinSoundManager {

    @Inject(method = "setListener", at = @At("TAIL"))
    private void futureold$flightListener(EntityPlayer player, float partial, CallbackInfo ci) {
        com.futureold.client.FlightWind.orientListener((SoundManager) (Object) this, partial);
    }
}
