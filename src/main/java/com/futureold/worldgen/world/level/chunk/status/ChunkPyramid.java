package com.futureold.worldgen.world.level.chunk.status;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.SectionPos;

/** Shim of 26.3's {@code ChunkPyramid}: its coordinate limit (the pyramid of FULL reaches 11 chunks). */
public final class ChunkPyramid {

    private static final int SAFETY_MARGIN_CHUNKS = (32 + 11 + 1) * 2;
    public static final int MAX_CHUNK_COORDINATE_VALUE = SectionPos.blockToSectionCoord(BlockPos.MAX_HORIZONTAL_COORDINATE) - SAFETY_MARGIN_CHUNKS;

    private ChunkPyramid() {}
}
