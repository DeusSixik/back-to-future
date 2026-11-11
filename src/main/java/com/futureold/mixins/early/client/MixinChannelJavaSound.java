package com.futureold.mixins.early.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import paulscode.sound.libraries.ChannelJavaSound;

/**
 * A streamed sound stopped under Java Sound (a jukebox's disc taken out) stops at once: paulscode only stops the
 * line, which keeps what it has buffered (about a second of the song) and plays it out; flushed, it is dropped, as
 * OpenAL's alSourceStop drops it. 26.3's sound engine stops a song at once.
 */
@Mixin(value = ChannelJavaSound.class, remap = false)
public abstract class MixinChannelJavaSound {

    @Inject(method = "stop", at = @At("RETURN"), remap = false)
    private void futureold$dropBuffered(CallbackInfo ci) {
        ChannelJavaSound self = (ChannelJavaSound) (Object) this;
        if (self.channelType == 1 && self.sourceDataLine != null) {
            self.sourceDataLine.flush();
        }
    }
}
