// Ported from Minecraft 26.4: net.minecraft.world.level.block.FallingBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public abstract class FallingBlock extends Block implements Fallable {
   public FallingBlock(final BlockBehaviour.Properties properties) {
      super(properties);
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
      ticks.scheduleTick(pos, this, this.getDelayAfterPlace());
      return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   protected int getDelayAfterPlace() {
      return 2;
   }

   public static boolean isFree(final BlockState state) {
      return state.isAir() || state.is(BlockTags.FIRE) || state.liquid() || state.canBeReplaced();
   }
}
