// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.placement.RarityFilter (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.RandomSource;

public record RarityFilter(int chance) implements PlacementFilter {
   public static final MapCodec<RarityFilter> CODEC = ExtraCodecs.POSITIVE_INT.fieldOf("chance").xmap(RarityFilter::new, RarityFilter::chance);

   public static RarityFilter onAverageOnceEvery(final int chance) {
      return new RarityFilter(chance);
   }

   @Override
   public boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos origin) {
      return random.nextFloat() < 1.0F / this.chance;
   }

   @Override
   public MapCodec<RarityFilter> codec() {
      return CODEC;
   }
}
