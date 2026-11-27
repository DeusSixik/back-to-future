// Ported from Minecraft 26.3: net.minecraft.world.level.block.CoralBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.FluidTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.FluidState;

public class CoralBlock extends Block {
   private final Block deadBlock;

   public CoralBlock(final Block deadBlock, final BlockBehaviour.Properties properties) {
      super(properties);
      this.deadBlock = deadBlock;
   }

   @Override
   protected BlockState updateShape(
      final BlockState state,
      final LevelReader level,
      final ScheduledTickAccess ticks,
      final BlockPos pos,
      final Direction directionToNeighbour,
      final BlockPos neighbourPos,
      final BlockState neighbourState,
      final RandomSource random
   ) {
      if (!this.scanForWater(level, pos)) {
         ticks.scheduleTick(pos, this, 60 + random.nextInt(40));
      }

      return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   protected boolean scanForWater(final BlockGetter level, final BlockPos blockPos) {
      for (Direction direction : Direction.values()) {
         FluidState fluidState = level.getFluidState(blockPos.relative(direction));
         if (fluidState.is(FluidTags.WATER)) {
            return true;
         }
      }

      return false;
   }
}
