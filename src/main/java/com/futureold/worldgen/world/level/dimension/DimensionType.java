package com.futureold.worldgen.world.level.dimension;

import com.futureold.worldgen.core.BlockPos;

/** Shim of 26.3's {@code DimensionType}: its limits, copied as they are. */
public final class DimensionType {

    public static final int BITS_FOR_Y = BlockPos.PACKED_Y_LENGTH;
    public static final int Y_SIZE = (1 << BITS_FOR_Y) - 32;
    public static final int MAX_Y = (Y_SIZE >> 1) - 1;
    public static final int MIN_Y = MAX_Y - Y_SIZE + 1;
    public static final int WAY_ABOVE_MAX_Y = MAX_Y << 4;
    public static final int WAY_BELOW_MIN_Y = MIN_Y << 4;

    private DimensionType() {}
}
