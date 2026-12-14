// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.PositionalRandomFactory (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.util.RandomSource;

public interface PositionalRandomFactory {
   default RandomSource at(final BlockPos pos) {
      return this.at(pos.getX(), pos.getY(), pos.getZ());
   }

   default RandomSource fromHashOf(final Identifier name) {
      return this.fromHashOf(name.toString());
   }

   RandomSource fromHashOf(final String name);

   RandomSource fromSeed(final long seed);

   RandomSource at(final int x, final int y, final int z);

   @VisibleForTesting
   void parityConfigString(StringBuilder sb);
}
