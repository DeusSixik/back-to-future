package com.futureold.worldgen.world.level.chunk;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.SectionPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/** Shim of 26.3's {@code LevelChunkSection}: a view of one section of a generated column (local coordinates). */
public final class LevelChunkSection {

    private final ChunkAccess chunk;
    private final int baseX;
    private final int baseY;
    private final int baseZ;

    LevelChunkSection(ChunkAccess chunk, int sectionY) {
        this.chunk = chunk;
        this.baseX = chunk.getPos().getMinBlockX();
        this.baseY = SectionPos.sectionToBlockCoord(sectionY);
        this.baseZ = chunk.getPos().getMinBlockZ();
    }

    /** 26.4's lock while generation writes (one thread writes a generated column here). */
    public void acquire() {}

    public void release() {}

    public BlockState getBlockState(int x, int y, int z) {
        return chunk.getBlockState(baseX + x, baseY + y, baseZ + z);
    }

    /** As 26.3's: the block only, without the chunk's heightmaps. */
    public BlockState setBlockState(int x, int y, int z, BlockState state, boolean checkThreading) {
        BlockState old = getBlockState(x, y, z);
        chunk.setBlockStateRaw(baseX + x, baseY + y, baseZ + z, state);
        return old;
    }

    /** 26.3's: whether the palette may hold a state matching (here: yes, unless the section is empty). */
    public boolean maybeHas(final java.util.function.Predicate<BlockState> predicate) {
        return chunk.hasSection(baseY);
    }

    static LevelChunkSection of(ChunkAccess chunk, int sectionIndex) {
        return new LevelChunkSection(chunk, chunk.getSectionYFromSectionIndex(sectionIndex));
    }

    static LevelChunkSection of(ChunkAccess chunk, BlockPos pos) {
        return new LevelChunkSection(chunk, SectionPos.blockToSectionCoord(pos.getY()));
    }
}
