package com.futureold;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/** The mod's settings (config/futureold.cfg). */
public final class ModConfig {

    /**
     * Which pillars a dragon respawn rebuilds (entity/DragonFight): false — the pillars 1.7.10 made in the End (found
     * by their obsidian under a bedrock top), true — 26.3's ring of ten (EndSpikeFeature, laid out by the world's
     * seed).
     */
    public static boolean respawnRingPillars;

    private ModConfig() {}

    public static void load(File file) {
        Configuration config = new Configuration(file);
        respawnRingPillars = config.getBoolean(
            "respawnRingPillars",
            "dragon",
            false,
            "Dragon respawn: rebuild 26.3's ring of ten pillars around 0,0 instead of the pillars already in the End.");
        if (config.hasChanged()) {
            config.save();
        }
    }
}
