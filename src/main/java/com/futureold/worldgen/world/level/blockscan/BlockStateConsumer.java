// Ported from Minecraft 26.4: net.minecraft.world.level.blockscan.BlockStateConsumer (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.blockscan;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.Continuation;
import com.futureold.worldgen.world.level.block.state.BlockState;

@FunctionalInterface
public interface BlockStateConsumer {
   Continuation apply(BlockPos pos, BlockState state);
}
