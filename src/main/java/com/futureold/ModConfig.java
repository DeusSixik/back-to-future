package com.futureold;

import java.io.File;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/** The mod's settings (config/futureold.cfg). */
public final class ModConfig {

    /**
     * Which pillars a dragon respawn rebuilds (entity/DragonFight): false — the pillars 1.7.10 made in the End (found
     * by their obsidian under a bedrock top), true — 26.3's ring of ten (EndSpikeFeature, laid out by the world's
     * seed).
     */
    public static boolean respawnRingPillars;

    /**
     * 26.3's Chunk Fade Time (Options.chunkSectionFadeInTime) in steps of 1/20 s, 0..40, 0.75 s by default
     * (client/ChunkFade); set in the video settings, kept here.
     */
    public static int chunkFadeSteps = 15;

    private static Configuration config;
    private static Property chunkFade;

    private ModConfig() {}

    public static void load(File file) {
        config = new Configuration(file);
        respawnRingPillars = config.getBoolean(
            "respawnRingPillars",
            "dragon",
            false,
            "Dragon respawn: rebuild 26.3's ring of ten pillars around 0,0 instead of the pillars already in the End.");
        chunkFade = config.get(
            "client",
            "chunkFadeTime",
            0.75,
            "How long in seconds chunks fade in when they are first rendered (0 to 2, by 0.05; 0: at once). Also in the video settings.",
            0.0,
            2.0);
        chunkFadeSteps = Math.max(0, Math.min(40, (int) Math.round(chunkFade.getDouble(0.75) * 20.0)));
        if (config.hasChanged()) {
            config.save();
        }
    }

    public static void setChunkFadeSteps(int steps) {
        chunkFadeSteps = Math.max(0, Math.min(40, steps));
    }

    /** Writes the client's settings changed in the game (the video settings closing). */
    public static void saveClient() {
        if (chunkFade == null) {
            return;
        }
        double seconds = chunkFadeSteps / 20.0;
        if (chunkFade.getDouble() != seconds) {
            chunkFade.set(seconds);
            config.save();
        }
    }
}
