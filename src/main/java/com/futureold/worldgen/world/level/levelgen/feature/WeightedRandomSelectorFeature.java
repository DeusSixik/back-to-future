// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.WeightedRandomSelectorFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.stream.Stream;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.random.WeightedList;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;

public record WeightedRandomSelectorFeature(WeightedList<Holder<PlacedFeature>> features) implements Feature {
   public static final MapCodec<WeightedRandomSelectorFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(WeightedList.codec(PlacedFeature.CODEC).fieldOf("features").forGetter(WeightedRandomSelectorFeature::features))
         .apply(i, WeightedRandomSelectorFeature::new)
   );

   @Override
   public MapCodec<WeightedRandomSelectorFeature> codec() {
      return CODEC;
   }

   @Override
   public Stream<Holder<Feature>> getSubFeatures() {
      return this.features.unwrap().stream().flatMap(weighted -> weighted.value().value().getFeatures());
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      Optional<Holder<PlacedFeature>> featureToPlace = this.features.getRandom(random);
      return featureToPlace.<Boolean>map(placedFeatureHolder -> placedFeatureHolder.value().place(level, chunkGenerator, random, origin)).orElse(false);
   }
}
