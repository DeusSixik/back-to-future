package com.futureold.worldgen.world.level.chunk;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;

/** Shim of 26.3's {@code BulkSectionAccess}: sections of the region's columns (no locks: a region is one thread's). */
public final class BulkSectionAccess implements AutoCloseable {

    private final WorldGenLevel level;

    public BulkSectionAccess(final WorldGenLevel level) {
        this.level = level;
    }

    public @Nullable LevelChunkSection getSection(final BlockPos pos) {
        if (level.isOutsideBuildHeight(pos.getY())) {
            return null;
        }
        ChunkAccess chunk = level.getChunk(pos);
        return chunk == null ? null : LevelChunkSection.of(chunk, pos);
    }

    public BlockState getBlockState(final BlockPos pos) {
        LevelChunkSection section = getSection(pos);
        return section == null ? Blocks.AIR.defaultBlockState()
            : section.getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
    }

    @Override
    public void close() {}
}
