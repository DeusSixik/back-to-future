package com.futureold.worldgen.world.level;

import java.util.function.Supplier;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.core.BlockPos;

/** Shim of 26.3's {@code WorldGenLevel}: the region features are placed in, and the level's generator behind it. */
public interface WorldGenLevel extends ServerLevelAccessor {

    long getSeed();

    default boolean ensureCanWrite(final BlockPos pos) {
        return true;
    }

    default void setCurrentlyGenerating(final @Nullable Supplier<String> currentlyGenerating) {}
}
