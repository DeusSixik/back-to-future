package com.futureold.waterlog;

import com.futureold.waterlog.data.ChunkMask;

/** Added to {@link net.minecraft.world.chunk.Chunk} by a mixin: the waterlogged cells of the chunk. */
public interface WaterlogChunk {

    /** The mask, or null if nothing in the chunk was ever waterlogged. */
    ChunkMask futureold$wlMaskOrNull();

    /** The mask, created if needed. */
    ChunkMask futureold$wlMask();

    /** Replaces the mask (loading, client packets). */
    void futureold$wlSetMask(ChunkMask mask);
}
