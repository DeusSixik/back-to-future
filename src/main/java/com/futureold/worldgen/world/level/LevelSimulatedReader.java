package com.futureold.worldgen.world.level;

import java.util.function.Predicate;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;

/** Shim of 26.3's {@code LevelSimulatedReader}. */
public interface LevelSimulatedReader {

    boolean isStateAtPosition(BlockPos pos, Predicate<BlockState> predicate);
}
