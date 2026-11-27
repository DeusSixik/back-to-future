// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.stateproviders;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockState;

public record WeightedStateProvider(WeightedList<BlockState> weightedList) implements BlockStateProvider {
   public static final MapCodec<WeightedStateProvider> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(WeightedList.nonEmptyCodec(BlockState.CODEC).fieldOf("entries").forGetter(o -> o.weightedList)).apply(i, WeightedStateProvider::new)
   );

   public WeightedStateProvider {
      if (weightedList.isEmpty()) {
         throw new IllegalArgumentException("Weighted list must have at least one entry");
      }
   }

   public WeightedStateProvider(final WeightedList.Builder<BlockState> weightedList) {
      this(weightedList.build());
   }

   @Override
   public MapCodec<WeightedStateProvider> codec() {
      return CODEC;
   }

   @Override
   public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
      return this.weightedList.getRandomOrThrow(random);
   }
}
