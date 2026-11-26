package com.futureold.worldgen.world.level.chunk;

/**
 * Shim of 26.3's {@code ChunkGenerator} until the decoration stage ports it (features, carvers by biome, mobs): what
 * the ported classes ask of a generator.
 */
public interface ChunkGenerator {

    int getMinY();

    int getGenDepth();

    int getSeaLevel();
}
