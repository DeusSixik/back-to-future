package com.futureold.worldgen.world.level;

import com.futureold.worldgen.world.level.chunk.ChunkGenerator;

/** Shim of 26.3's {@code WorldGenLevel}: the region features are placed in, and the level's generator behind it. */
public interface WorldGenLevel extends LevelAccessor {

    long getSeed();

    Level getLevel();

    /** What 26.3 reaches through {@code getLevel().getChunkSource()}: the level's generator. */
    interface Level {

        ChunkSource getChunkSource();
    }

    interface ChunkSource {

        ChunkGenerator getGenerator();
    }
}
