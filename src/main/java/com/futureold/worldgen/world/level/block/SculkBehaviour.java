// Ported from Minecraft 26.3: net.minecraft.world.level.block.SculkBehaviour (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.Collection;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.annotations.Nullable;

public interface SculkBehaviour {

   default byte getSculkSpreadDelay() {
      return 1;
   }

   default void onDischarged(final LevelAccessor level, final BlockState state, final BlockPos pos, final RandomSource random) {
   }

   default boolean depositCharge(final LevelAccessor level, final BlockPos pos, final RandomSource random) {
      return false;
   }

   default boolean attemptSpreadVein(
      final LevelAccessor level, final BlockPos pos, final BlockState state, final @Nullable Collection<Direction> facings, final boolean postProcess
   ) {
      return ((MultifaceSpreadeableBlock)Blocks.SCULK_VEIN).getSpreader().spreadAll(state, level, pos, postProcess) > 0L;
   }

   default boolean canChangeBlockStateOnSpread() {
      return true;
   }

   default int updateDecayDelay(final int age) {
      return 1;
   }
}
