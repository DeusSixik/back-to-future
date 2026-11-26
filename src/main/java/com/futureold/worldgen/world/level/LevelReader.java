package com.futureold.worldgen.world.level;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/** Shim of 26.3's {@code LevelReader}: what generation reads of a level (methods added as ported classes call them). */
public interface LevelReader extends LevelHeightAccessor {

    BlockState getBlockState(BlockPos pos);

    int getSeaLevel();
}
