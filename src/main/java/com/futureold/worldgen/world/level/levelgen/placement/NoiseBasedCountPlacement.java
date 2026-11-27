// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.biome.Biome;

public record NoiseBasedCountPlacement(int noiseToCountRatio, double noiseFactor, double noiseOffset) implements RepeatingPlacement {
   public static final MapCodec<NoiseBasedCountPlacement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.INT.fieldOf("noise_to_count_ratio").forGetter(NoiseBasedCountPlacement::noiseToCountRatio),
            Codec.DOUBLE.fieldOf("noise_factor").forGetter(NoiseBasedCountPlacement::noiseFactor),
            Codec.DOUBLE.optionalFieldOf("noise_offset", 0.0).forGetter(NoiseBasedCountPlacement::noiseOffset)
         )
         .apply(i, NoiseBasedCountPlacement::new)
   );

   public static NoiseBasedCountPlacement of(final int noiseToCountRatio, final double noiseFactor, final double noiseOffset) {
      return new NoiseBasedCountPlacement(noiseToCountRatio, noiseFactor, noiseOffset);
   }

   @Override
   public int count(final RandomSource random, final BlockPos origin) {
      double flowerNoise = Biome.BIOME_INFO_NOISE.get(origin.getX() / this.noiseFactor, origin.getZ() / this.noiseFactor);
      return (int)Math.ceil((flowerNoise + this.noiseOffset) * this.noiseToCountRatio);
   }

   @Override
   public MapCodec<NoiseBasedCountPlacement> codec() {
      return CODEC;
   }
}
