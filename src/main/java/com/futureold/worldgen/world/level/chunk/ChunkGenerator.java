package com.futureold.worldgen.world.level.chunk;

import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.world.level.biome.Biome;
import com.futureold.worldgen.world.level.biome.BiomeGenerationSettings;

/**
 * Shim of 26.3's {@code ChunkGenerator} (an abstract class there, with structures): what the ported classes ask of a
 * generator. The decoration (26.3's applyBiomeDecoration) is the platform's Terrain26.
 */
public interface ChunkGenerator {

    int getMinY();

    int getGenDepth();

    int getSeaLevel();

    /** 26.3's: the generation settings of a biome (its own; 26.3's generationSettingsGetter is Biome::getGenerationSettings). */
    default BiomeGenerationSettings getBiomeGenerationSettings(final Holder<Biome> biome) {
        return biome.value().getGenerationSettings();
    }
}
