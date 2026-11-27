package com.futureold.worldgen.world.level;

import java.util.function.Predicate;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.material.FluidState;

/** Shim of 26.3's {@code LevelSimulatedReader} (without block entities). */
public interface LevelSimulatedReader {

    boolean isStateAtPosition(BlockPos pos, Predicate<BlockState> predicate);

    boolean isFluidAtPosition(BlockPos pos, Predicate<FluidState> predicate);

    BlockPos getHeightmapPos(Heightmap.Types type, BlockPos pos);
}
