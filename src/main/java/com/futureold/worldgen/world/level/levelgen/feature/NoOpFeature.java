// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.NoOpFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;

public record NoOpFeature() implements Feature {
   public static final MapCodec<NoOpFeature> CODEC = MapCodec.unit(NoOpFeature::new);

   @Override
   public MapCodec<NoOpFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      return true;
   }
}
