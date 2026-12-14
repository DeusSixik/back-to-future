// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.placement.RepeatingPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.function.Consumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.RandomSource;

public interface RepeatingPlacement extends PlacementModifier {
   int count(RandomSource random, BlockPos origin);

   @Override
   default void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
      int count = this.count(random, origin);

      for (int i = 0; i < count; i++) {
         output.accept(origin);
      }
   }

   @Override
   default InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
      return inputDomain;
   }

   @Override
   MapCodec<? extends RepeatingPlacement> codec();
}
