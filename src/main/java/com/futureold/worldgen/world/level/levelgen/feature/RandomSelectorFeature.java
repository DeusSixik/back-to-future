// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.RandomSelectorFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Stream;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;

@Deprecated
public record RandomSelectorFeature(List<WeightedPlacedFeature> features, Holder<PlacedFeature> defaultFeature) implements Feature {
   public static final MapCodec<RandomSelectorFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            WeightedPlacedFeature.CODEC.listOf().fieldOf("features").forGetter(RandomSelectorFeature::features),
            PlacedFeature.CODEC.fieldOf("default").forGetter(RandomSelectorFeature::defaultFeature)
         )
         .apply(i, RandomSelectorFeature::new)
   );

   @Override
   public MapCodec<RandomSelectorFeature> codec() {
      return CODEC;
   }

   @Override
   public Stream<Holder<Feature>> getSubFeatures() {
      return Stream.concat(this.features.stream().flatMap(weighted -> weighted.feature().value().getFeatures()), this.defaultFeature.value().getFeatures());
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      for (WeightedPlacedFeature feature : this.features) {
         if (random.nextFloat() < feature.chance()) {
            return feature.place(level, chunkGenerator, random, origin);
         }
      }

      return this.defaultFeature.value().place(level, chunkGenerator, random, origin);
   }
}
