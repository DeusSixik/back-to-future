package com.futureold.mixins.early.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MusicTicker;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.3's music (client/Music26) in place of 1.7.10's: its biomes', under water, fading in the pale garden. */
@Mixin(MusicTicker.class)
public abstract class MixinMusicTicker {

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void futureold$music26(CallbackInfo ci) {
        com.futureold.client.Music26.tick(Minecraft.getMinecraft());
        ci.cancel();
    }
}
