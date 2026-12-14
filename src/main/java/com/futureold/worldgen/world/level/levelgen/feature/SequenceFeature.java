// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.SequenceFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.placement.FeaturePlacer;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;

public record SequenceFeature(HolderSet<PlacedFeature> features) implements Feature {
   public static final MapCodec<SequenceFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(ExtraCodecs.nonEmptyHolderSet(PlacedFeature.LIST_CODEC).fieldOf("features").forGetter(SequenceFeature::features))
         .apply(i, SequenceFeature::new)
   );

   @Override
   public MapCodec<SequenceFeature> codec() {
      return CODEC;
   }

   @Override
   public Stream<Holder<Feature>> getSubFeatures() {
      return this.features.stream().flatMap(f -> f.value().getFeatures());
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      FeaturePlacer placer = new FeaturePlacer(level, chunkGenerator);

      for (Holder<PlacedFeature> feature : this.features) {
         if (!placer.place(feature.value(), random, origin)) {
            return false;
         }
      }

      return true;
   }
}
