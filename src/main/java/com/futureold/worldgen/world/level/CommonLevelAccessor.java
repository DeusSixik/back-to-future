package com.futureold.worldgen.world.level;

import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

/** Shim of 26.3's {@code CommonLevelAccessor}: no entities in generation, so nothing obstructs a shape. */
public interface CommonLevelAccessor extends LevelReader, LevelSimulatedRW {

    default boolean isUnobstructed(final @Nullable Object source, final VoxelShape shape) {
        return true;
    }

    @Override
    default BlockPos getHeightmapPos(final Heightmap.Types type, final BlockPos pos) {
        return LevelReader.super.getHeightmapPos(type, pos);
    }
}
