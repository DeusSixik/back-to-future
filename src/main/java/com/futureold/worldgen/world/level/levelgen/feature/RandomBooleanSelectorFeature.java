// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.RandomBooleanSelectorFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;

public record RandomBooleanSelectorFeature(Holder<PlacedFeature> featureTrue, Holder<PlacedFeature> featureFalse) implements Feature {
   public static final MapCodec<RandomBooleanSelectorFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            PlacedFeature.CODEC.fieldOf("feature_true").forGetter(RandomBooleanSelectorFeature::featureTrue),
            PlacedFeature.CODEC.fieldOf("feature_false").forGetter(RandomBooleanSelectorFeature::featureFalse)
         )
         .apply(i, RandomBooleanSelectorFeature::new)
   );

   @Override
   public MapCodec<RandomBooleanSelectorFeature> codec() {
      return CODEC;
   }

   @Override
   public Stream<Holder<Feature>> getSubFeatures() {
      return Stream.concat(this.featureTrue.value().getFeatures(), this.featureFalse.value().getFeatures());
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      boolean result = random.nextBoolean();
      return (result ? this.featureTrue : this.featureFalse).value().place(level, chunkGenerator, random, origin);
   }
}
