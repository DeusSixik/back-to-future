// Ported from Minecraft 26.3: net.minecraft.world.level.block.ConcretePowderBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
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

public class ConcretePowderBlock extends FallingBlock {
   private final Block concrete;

   public ConcretePowderBlock(final Block concrete, final BlockBehaviour.Properties properties) {
      super(properties);
      this.concrete = concrete;
   }

   private static boolean shouldSolidify(final BlockGetter level, final BlockPos pos, final BlockState replacedBlock) {
      return canSolidify(replacedBlock) || touchesLiquid(level, pos);
   }

   private static boolean touchesLiquid(final BlockGetter level, final BlockPos pos) {
      boolean touchesLiquid = false;
      BlockPos.MutableBlockPos testPos = pos.mutable();

      for (Direction direction : Direction.values()) {
         BlockState blockState = level.getBlockState(testPos);
         if (direction != Direction.DOWN || canSolidify(blockState)) {
            testPos.setWithOffset(pos, direction);
            blockState = level.getBlockState(testPos);
            if (canSolidify(blockState) && !blockState.isFaceSturdy(level, pos, direction.getOpposite())) {
               touchesLiquid = true;
               break;
            }
         }
      }

      return touchesLiquid;
   }

   private static boolean canSolidify(final BlockState state) {
      return state.getFluidState().is(FluidTags.WATER);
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
      return touchesLiquid(level, pos)
         ? this.concrete.defaultBlockState()
         : super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }
}
