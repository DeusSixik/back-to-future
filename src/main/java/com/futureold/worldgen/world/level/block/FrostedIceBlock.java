// Ported from Minecraft 26.4: net.minecraft.world.level.block.FrostedIceBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class FrostedIceBlock extends CrackingIceBlock {
   private static final int NEIGHBORS_TO_AGE = 4;
   private static final int NEIGHBORS_TO_MELT = 2;
   private static final int MIN_TICK_DELAY = 20;
   private static final int MAX_TICK_DELAY = 40;

   public FrostedIceBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   private boolean fewerNeigboursThan(final BlockGetter level, final BlockPos pos, final int limit) {
      int result = 0;
      BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();

      for (Direction direction : Direction.values()) {
         neighborPos.setWithOffset(pos, direction);
         if (level.getBlockState(neighborPos).is(this)) {
            if (++result >= limit) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   protected int getTickDelay(final RandomSource random) {
      return Mth.nextInt(random, 20, 40);
   }
}
