// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.placement.PlacementFilter (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.function.Consumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.RandomSource;

public interface PlacementFilter extends PlacementModifier {
   @Override
   default void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
      if (this.shouldPlace(context, random, origin)) {
         output.accept(origin);
      }
   }

   @Override
   default InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
      return inputDomain;
   }

   boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos origin);

   @Override
   MapCodec<? extends PlacementFilter> codec();
}
