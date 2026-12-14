// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.densityfunction.generator.ConstantFunction (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.densityfunction.generator;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.Interval;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityBuffer;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunction;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunctions;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensitySampler;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityVolume;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DfRewriteRule;
import com.futureold.worldgen.world.level.levelgen.densityfunction.SamplerContext;

public record ConstantFunction(float value) implements DensityFunction {
   public static final MapCodec<ConstantFunction> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(DensityFunctions.NOISE_VALUE_CODEC.fieldOf("value").forGetter(ConstantFunction::value)).apply(i, ConstantFunction::new)
   );

   @Override
   public DensitySampler compileSampler(final DensityFunction.CompileContext context) {
      return new ConstantFunction.Sampler(this.value);
   }

   @Override
   public Interval range() {
      return Interval.ofExact(this.value);
   }

   @Override
   public @DensityFunction.Axes int domainAxes() {
      return 0;
   }

   @Override
   public MapCodec<ConstantFunction> codec() {
      return CODEC;
   }

   @Override
   public DensityFunction rewriteChildren(final DfRewriteRule rule) {
      return this;
   }

   public record Sampler(float value) implements DensitySampler {
      @Override
      public void sampleVolume(final SamplerContext context, final DensityBuffer outputBuffer, final DensityVolume volume) {
         outputBuffer.fill(this.value);
      }

      @Override
      public float sampleValue(final SamplerContext context, final int blockX, final int blockY, final int blockZ) {
         return this.value;
      }
   }
}
