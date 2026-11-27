// Ported from Minecraft 26.3: net.minecraft.world.level.block.LiquidBlockContainer (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.Fluid;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.annotations.Nullable;

public interface LiquidBlockContainer {
   boolean canPlaceLiquid(BlockGetter level, BlockPos pos, BlockState state, Fluid type);

   boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState);
}
