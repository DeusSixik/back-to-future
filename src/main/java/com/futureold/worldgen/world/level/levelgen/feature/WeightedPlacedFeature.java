// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;

@Deprecated
public record WeightedPlacedFeature(Holder<PlacedFeature> feature, float chance) {
   public static final Codec<WeightedPlacedFeature> CODEC = RecordCodecBuilder.create(
      i -> i.group(PlacedFeature.CODEC.fieldOf("feature").forGetter(f -> f.feature), Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(f -> f.chance))
         .apply(i, WeightedPlacedFeature::new)
   );

   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      return this.feature.value().place(level, chunkGenerator, random, origin);
   }
}
