package com.futureold.mixins.early.client;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import paulscode.sound.Library;
import paulscode.sound.Source;

/**
 * With every channel busy, a new sound is not played (as 26.3's channel pool does) instead of taking the channel of a
 * sound still playing. Under Java Sound (Sound Switcher puts it first) taking a channel closes its clip, and a clip
 * closed while it drains its last buffer stalls the sound thread, and with it the game, for two seconds: the JDK's
 * DirectClip.implClose waits for the clip's thread under the mixer's lock, which that thread needs to stop itself.
 */
@Mixin(value = Library.class, remap = false)
public abstract class MixinSoundLibrary {

    /** getNextChannel's second pass takes any channel whose sound is not a priority one: count every one as such. */
    @Redirect(
        method = "getNextChannel",
        at = @At(value = "FIELD", target = "Lpaulscode/sound/Source;priority:Z", opcode = Opcodes.GETFIELD),
        remap = false)
    private boolean futureold$keepPlaying(Source source) {
        return true;
    }
}
