package com.futureold.worldgen.world.ticks;

import com.futureold.worldgen.core.BlockPos;

/** Shim of 26.3's {@code LevelTickAccess}: whether a tick is waiting at a position (the region's list of them). */
public interface LevelTickAccess<T> {

    boolean hasScheduledTick(BlockPos pos, T type);

    default boolean willTickThisTick(final BlockPos pos, final T type) {
        return false;
    }
}
