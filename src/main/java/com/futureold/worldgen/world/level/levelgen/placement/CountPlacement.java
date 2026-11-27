// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.placement.CountPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.ConstantInt;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;

public record CountPlacement(IntProvider count) implements RepeatingPlacement {
   public static final MapCodec<CountPlacement> CODEC = IntProviders.codec(0, 4096).fieldOf("count").xmap(CountPlacement::new, CountPlacement::count);

   public static CountPlacement of(final IntProvider count) {
      return new CountPlacement(count);
   }

   public static CountPlacement of(final int count) {
      return of(ConstantInt.of(count));
   }

   @Override
   public int count(final RandomSource random, final BlockPos origin) {
      return this.count.sample(random);
   }

   @Override
   public MapCodec<CountPlacement> codec() {
      return CODEC;
   }
}
