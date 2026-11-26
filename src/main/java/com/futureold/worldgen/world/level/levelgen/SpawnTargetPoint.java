// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.SpawnTargetPoint (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen;

import com.futureold.worldgen.serialization.Codec;
import java.util.Map;
import java.util.Map.Entry;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.world.level.biome.Climate;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunction;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensitySamplerSet;

public record SpawnTargetPoint(Map<Holder<DensityFunction>, Climate.Parameter> parameters) {
   public static final Codec<SpawnTargetPoint> CODEC = Codec.unboundedMap(DensityFunction.REFERENCE_CODEC, Climate.Parameter.CODEC)
      .xmap(SpawnTargetPoint::new, SpawnTargetPoint::parameters);

   public long sampleFitness(final DensitySamplerSet samplers, final int blockX, final int blockY, final int blockZ) {
      long fitness = 0L;

      for (Entry<Holder<DensityFunction>, Climate.Parameter> parameter : this.parameters.entrySet()) {
         DensityFunction function = parameter.getKey().value();
         long value = Climate.quantizeCoord(samplers.sampleValue(function, blockX, blockY, blockZ));
         fitness += Mth.square(parameter.getValue().distance(value));
      }

      return fitness;
   }
}
