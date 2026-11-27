package com.futureold.worldgen.world.level;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.material.Fluid;
import com.futureold.worldgen.world.ticks.LevelTickAccess;

/**
 * Shim of 26.3's {@code ScheduledTickAccess}: a tick of a block or a fluid asked for at a position. The region keeps
 * them for the game, which runs them when the chunk is loaded (26.3's ProtoChunk tick containers).
 */
public interface ScheduledTickAccess {

    void scheduleTick(BlockPos pos, Block type, int tickDelay);

    void scheduleTick(BlockPos pos, Fluid type, int tickDelay);

    LevelTickAccess<Block> getBlockTicks();

    LevelTickAccess<Fluid> getFluidTicks();
}
