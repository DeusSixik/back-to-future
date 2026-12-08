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

    /**
     * 26.3's (NoiseBasedChunkGenerator's): the height of the first block of the column the heightmap's predicate stops
     * at, from the noise alone (platform/Terrain26). The structures that stand on the surface need it (villages).
     */
    default int getBaseHeight(final int x, final int z, final com.futureold.worldgen.world.level.levelgen.Heightmap.Types type,
        final com.futureold.worldgen.world.level.LevelHeightAccessor heightAccessor, final com.futureold.worldgen.world.level.levelgen.RandomState randomState) {
        throw new UnsupportedOperationException("futureold: NoiseBasedChunkGenerator.getBaseHeight is not ported yet");
    }

    /** 26.3's (NoiseBasedChunkGenerator's): the column from the noise alone (ruined portals stand on 3 of 4 corners). */
    default com.futureold.worldgen.world.level.NoiseColumn getBaseColumn(final int x, final int z,
        final com.futureold.worldgen.world.level.LevelHeightAccessor heightAccessor, final com.futureold.worldgen.world.level.levelgen.RandomState randomState) {
        throw new UnsupportedOperationException("futureold: NoiseBasedChunkGenerator.getBaseColumn is not ported yet");
    }

    default int getFirstFreeHeight(final int x, final int z, final com.futureold.worldgen.world.level.levelgen.Heightmap.Types type,
        final com.futureold.worldgen.world.level.LevelHeightAccessor heightAccessor, final com.futureold.worldgen.world.level.levelgen.RandomState randomState) {
        return this.getBaseHeight(x, z, type, heightAccessor, randomState);
    }

    default int getFirstOccupiedHeight(final int x, final int z, final com.futureold.worldgen.world.level.levelgen.Heightmap.Types type,
        final com.futureold.worldgen.world.level.LevelHeightAccessor heightAccessor, final com.futureold.worldgen.world.level.levelgen.RandomState randomState) {
        return this.getBaseHeight(x, z, type, heightAccessor, randomState) - 1;
    }
}
