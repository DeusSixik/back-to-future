package com.futureold.mixins.early.client;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import paulscode.sound.Channel;
import paulscode.sound.Library;
import paulscode.sound.Source;

/**
 * With every channel busy, a new sound is not played (as 26.3's channel pool does) instead of taking the channel of a
 * sound still playing. Under Java Sound (Sound Switcher puts it first) taking a channel closes its clip, and a clip
 * closed while it drains its last buffer stalls the sound thread, and with it the game, for two seconds: the JDK's
 * DirectClip.implClose waits for the clip's thread under the mixer's lock, which that thread needs to stop itself.
 * <p>
 * The pool is 26.3's, not paulscode's 28: 26.3 asks OpenAL for its sources (255) and keeps 8 for streaming, so some
 * 247 sounds play at once. With 28, the ambient sounds of a trial chamber's dozens of spawners took every channel, and
 * the player's own (fireworks, elytra wind, blocks) did not play. Under Java Sound every channel that played keeps an
 * open clip, and each open clip a thread of its own, so there 128. A backend that cannot make more stops the pool
 * early (Library.init: a null channel).
 * <p>
 * A sound left without a channel is logged (at most every 5 s) with what holds the channels.
 */
@Mixin(value = Library.class, remap = false)
public abstract class MixinSoundLibrary {

    @Unique
    private static final org.apache.logging.log4j.Logger futureold$LOG = org.apache.logging.log4j.LogManager
        .getLogger("futureold-sound");

    @Unique
    private static long futureold$loggedAt;

    @Shadow
    protected List<Channel> normalChannels;

    /** 26.3's static pool (Library.init: 255 OpenAL sources less 8 streaming). */
    @Unique
    private static final int FUTUREOLD$OPENAL_CHANNELS = 247;

    /** Java Sound: an open clip and its thread for each channel that played. */
    @Unique
    private static final int FUTUREOLD$JAVA_SOUND_CHANNELS = 128;

    /** The normal channels, in the constructor (their names' array) and in init (the channels) alike. */
    @Redirect(
        method = { "<init>", "init" },
        at = @At(value = "INVOKE", target = "Lpaulscode/sound/SoundSystemConfig;getNumberNormalChannels()I"),
        remap = false)
    private int futureold$normalChannels() {
        return this.getClass()
            .getName()
            .endsWith("LibraryJavaSound") ? FUTUREOLD$JAVA_SOUND_CHANNELS : FUTUREOLD$OPENAL_CHANNELS;
    }

    /** getNextChannel's second pass takes any channel whose sound is not a priority one: count every one as such. */
    @Redirect(
        method = "getNextChannel",
        at = @At(value = "FIELD", target = "Lpaulscode/sound/Source;priority:Z", opcode = Opcodes.GETFIELD),
        remap = false)
    private boolean futureold$keepPlaying(Source source) {
        return true;
    }

    @Inject(method = "getNextChannel", at = @At("RETURN"), remap = false)
    private void futureold$noChannel(Source source, CallbackInfoReturnable<Channel> cir) {
        if (cir.getReturnValue() != null || source == null || source.toStream) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - futureold$loggedAt < 5000L) {
            return;
        }
        futureold$loggedAt = now;
        Map<String, Integer> holders = new TreeMap<>();
        List<Channel> channels = this.normalChannels;
        if (channels != null) {
            for (Channel c : channels) {
                Source s = c == null ? null : c.attachedSource;
                String key = s == null ? "(free)"
                    : (s.filenameURL == null ? "?" : s.filenameURL.getFilename()) + (s.toLoop ? " loop" : "")
                        + (s.playing() ? "" : " stopped");
                holders.merge(key, 1, Integer::sum);
            }
        }
        futureold$LOG.warn(
            "No free sound channel for {} ({} channels): {}",
            source.filenameURL == null ? "?" : source.filenameURL.getFilename(),
            channels == null ? 0 : channels.size(),
            holders);
    }
}
