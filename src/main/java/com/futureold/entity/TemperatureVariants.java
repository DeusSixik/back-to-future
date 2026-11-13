package com.futureold.entity;

import java.util.List;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

/**
 * 26.3's TemperatureVariants spawn conditions (frogs, farm animals): a warm variant in its biome tag, a cold one in its
 * tag, else the temperate fallback. Vanilla's biomes by id (their 26.3 names in the tags); other mods' by their type:
 * jungles, savannas, the Nether, mesas, hot sandy ones warm; snowy ones and the End cold.
 */
public final class TemperatureVariants {

    public static final int TEMPERATE = 0;
    public static final int WARM = 1;
    public static final int COLD = 2;

    private TemperatureVariants() {}

    /** The variant of a biome by the ids (1.7.10's) of the warm and the cold tag. */
    public static int of(BiomeGenBase biome, List<Integer> warm, List<Integer> cold) {
        if (biome == null) {
            return TEMPERATE;
        }
        if (vanilla(biome)) {
            if (warm.contains(biome.biomeID)) {
                return WARM;
            }
            return cold.contains(biome.biomeID) ? COLD : TEMPERATE;
        }
        if (BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.JUNGLE)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SAVANNA)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.NETHER)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.MESA)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.HOT)
                && BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SANDY)) {
            return WARM;
        }
        if (BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SNOWY)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.END)) {
            return COLD;
        }
        return TEMPERATE;
    }

    static boolean vanilla(BiomeGenBase biome) {
        return biome != null && biome.getClass()
            .getName()
            .startsWith("net.minecraft.");
    }
}
