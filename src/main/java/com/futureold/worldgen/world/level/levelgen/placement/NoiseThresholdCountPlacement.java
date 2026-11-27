// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.biome.Biome;

public record NoiseThresholdCountPlacement(double noiseLevel, int belowNoise, int aboveNoise) implements RepeatingPlacement {
   public static final MapCodec<NoiseThresholdCountPlacement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.DOUBLE.fieldOf("noise_level").forGetter(NoiseThresholdCountPlacement::noiseLevel),
            Codec.INT.fieldOf("below_noise").forGetter(NoiseThresholdCountPlacement::belowNoise),
            Codec.INT.fieldOf("above_noise").forGetter(NoiseThresholdCountPlacement::aboveNoise)
         )
         .apply(i, NoiseThresholdCountPlacement::new)
   );

   public static NoiseThresholdCountPlacement of(final double noiseLevel, final int belowNoise, final int aboveNoise) {
      return new NoiseThresholdCountPlacement(noiseLevel, belowNoise, aboveNoise);
   }

   @Override
   public int count(final RandomSource random, final BlockPos origin) {
      double flowerNoise = Biome.BIOME_INFO_NOISE.get(origin.getX() / 200.0, origin.getZ() / 200.0);
      return flowerNoise < this.noiseLevel ? this.belowNoise : this.aboveNoise;
   }

   @Override
   public MapCodec<NoiseThresholdCountPlacement> codec() {
      return CODEC;
   }
}
