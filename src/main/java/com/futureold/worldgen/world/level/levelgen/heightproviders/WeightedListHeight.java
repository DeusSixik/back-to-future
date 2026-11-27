// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.heightproviders.WeightedListHeight (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.heightproviders;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.world.level.levelgen.WorldGenerationContext;

public class WeightedListHeight extends HeightProvider {
   public static final MapCodec<WeightedListHeight> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(WeightedList.nonEmptyCodec(HeightProvider.CODEC).fieldOf("distribution").forGetter(c -> c.distribution)).apply(i, WeightedListHeight::new)
   );
   private final WeightedList<HeightProvider> distribution;

   public WeightedListHeight(final WeightedList<HeightProvider> distribution) {
      this.distribution = distribution;
   }

   @Override
   public int sample(final RandomSource random, final WorldGenerationContext heightAccessor) {
      return this.distribution.getRandomOrThrow(random).sample(random, heightAccessor);
   }

   @Override
   public HeightProviderType<?> getType() {
      return HeightProviderType.WEIGHTED_LIST;
   }
}
