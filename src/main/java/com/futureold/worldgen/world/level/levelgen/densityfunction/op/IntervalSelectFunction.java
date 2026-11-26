// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.densityfunction.op.IntervalSelectFunction (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.densityfunction.op;

import com.futureold.worldgen.guava.Comparators;
import com.google.common.collect.Lists;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.DataResult;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.fastutil.floats.FloatArrayList;
import com.futureold.worldgen.fastutil.floats.FloatList;
import java.util.List;
import java.util.function.Function;
import com.futureold.worldgen.util.Interval;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityBuffer;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunction;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunctions;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensitySampler;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityVolume;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DfRewriteRule;
import com.futureold.worldgen.world.level.levelgen.densityfunction.SamplerContext;
import com.futureold.worldgen.world.level.levelgen.densityfunction.ScopedDensityBuffer;
import org.apache.commons.lang3.mutable.MutableBoolean;

public record IntervalSelectFunction(DensityFunction input, FloatList thresholds, List<DensityFunction> functions) implements DensityFunction {
   private static final Codec<FloatList> THRESHOLDS_CODEC = DensityFunctions.NOISE_VALUE_CODEC.listOf().xmap(FloatArrayList::new, Function.identity());
   public static final MapCodec<IntervalSelectFunction> CODEC = RecordCodecBuilder.<IntervalSelectFunction>mapCodec(
         i -> i.group(
               DensityFunction.CODEC.fieldOf("input").forGetter(IntervalSelectFunction::input),
               THRESHOLDS_CODEC.fieldOf("thresholds").forGetter(IntervalSelectFunction::thresholds),
               DensityFunction.CODEC.listOf(2, Integer.MAX_VALUE).fieldOf("functions").forGetter(IntervalSelectFunction::functions)
            )
            .apply(i, IntervalSelectFunction::new)
      )
      .validate(IntervalSelectFunction::validate);

   private DataResult<IntervalSelectFunction> validate() {
      if (this.thresholds.size() != this.functions.size() - 1) {
         return DataResult.error(
            () -> "Expected " + (this.functions.size() - 1) + " thresholds for " + this.functions.size() + " functions, but got " + this.thresholds.size()
         );
      } else {
         return !Comparators.isInOrder(this.thresholds, Float::compare)
            ? DataResult.error(() -> "Threshold values must be ordered from smallest to largest")
            : DataResult.success(this);
      }
   }

   @Override
   public DensitySampler compileSampler(final DensityFunction.CompileContext context) {
      DensitySampler input = this.input.compileSampler(context);
      if (this.thresholds.size() == 1) {
         float threshold = this.thresholds.getFloat(0);
         DensitySampler ifBelow = this.functions.getFirst().compileSampler(context);
         DensitySampler ifAbove = this.functions.getLast().compileSampler(context);
         return new IntervalSelectFunction.SingleThresholdSampler(input, threshold, ifBelow, ifAbove);
      } else {
         return new IntervalSelectFunction.Sampler(
            input, this.thresholds.toFloatArray(), this.functions.stream().map(function -> function.compileSampler(context)).toArray(DensitySampler[]::new)
         );
      }
   }

   @Override
   public DensityFunction rewriteChildren(final DfRewriteRule rule) {
      DensityFunction input = rule.rewrite(this.input);
      MutableBoolean functionsChanged = new MutableBoolean();
      List<DensityFunction> functions = this.functions.stream().map(function -> {
         DensityFunction newFunction = rule.rewrite(function);
         if (newFunction != function) {
            functionsChanged.setTrue();
         }

         return newFunction;
      }).toList();
      return input == this.input && !functionsChanged.booleanValue() ? this : new IntervalSelectFunction(input, this.thresholds, functions);
   }

   @Override
   public Interval range() {
      return Interval.encapsulating(Lists.transform(this.functions, DensityFunction::range));
   }

   @Override
   public @DensityFunction.Axes int domainAxes() {
      int axes = this.input.domainAxes();

      for (DensityFunction function : this.functions) {
         axes |= function.domainAxes();
      }

      return axes;
   }

   @Override
   public MapCodec<IntervalSelectFunction> codec() {
      return CODEC;
   }

   private record Sampler(DensitySampler input, float[] thresholds, DensitySampler[] samplers) implements DensitySampler {
      @Override
      public void sampleVolume(final SamplerContext context, final DensityBuffer outputBuffer, final DensityVolume volume) {
         this.input.sampleVolume(context, outputBuffer, volume);
         ScopedDensityBuffer[] buffers = new ScopedDensityBuffer[this.samplers.length];

         try {
            for (int i = 0; i < this.samplers.length; i++) {
               ScopedDensityBuffer buffer = context.acquireBuffer(volume);
               buffers[i] = buffer;
               this.samplers[i].sampleVolume(context, buffer, volume);
            }

            for (int i = 0; i < outputBuffer.size(); i++) {
               int samplerIndex = this.selectSamplerIndex(outputBuffer.get(i));
               outputBuffer.set(i, buffers[samplerIndex].get(i));
            }
         } finally {
            ScopedDensityBuffer[] var10 = buffers;
            int var11 = var10.length;
            int var12 = 0;

            while (true) {
               if (var12 >= var11) {
                  break; // futureold: the decompiler lost the break
               } else {
                  ScopedDensityBuffer buffer = var10[var12];
                  if (buffer != null) {
                     buffer.close();
                  }

                  var12++;
               }
            }
         }
      }

      @Override
      public float sampleValue(final SamplerContext context, final int blockX, final int blockY, final int blockZ) {
         float input = this.input.sampleValue(context, blockX, blockY, blockZ);
         return this.samplers[this.selectSamplerIndex(input)].sampleValue(context, blockX, blockY, blockZ);
      }

      private int selectSamplerIndex(final float input) {
         for (int i = 0; i < this.thresholds.length; i++) {
            if (input < this.thresholds[i]) {
               return i;
            }
         }

         return this.samplers.length - 1;
      }
   }

   private record SingleThresholdSampler(DensitySampler input, float threshold, DensitySampler ifBelow, DensitySampler ifAbove) implements DensitySampler {
      @Override
      public void sampleVolume(final SamplerContext context, final DensityBuffer outputBuffer, final DensityVolume volume) {
         this.input.sampleVolume(context, outputBuffer, volume);

         try (ScopedDensityBuffer ifBelowBuffer = context.acquireBuffer(volume)) {
            this.ifBelow.sampleVolume(context, ifBelowBuffer, volume);

            try (ScopedDensityBuffer ifAboveBuffer = context.acquireBuffer(volume)) {
               this.ifAbove.sampleVolume(context, ifAboveBuffer, volume);

               for (int i = 0; i < outputBuffer.size(); i++) {
                  float input = outputBuffer.get(i);
                  outputBuffer.set(i, input < this.threshold ? ifBelowBuffer.get(i) : ifAboveBuffer.get(i));
               }
            }
         }
      }

      @Override
      public float sampleValue(final SamplerContext context, final int blockX, final int blockY, final int blockZ) {
         float input = this.input.sampleValue(context, blockX, blockY, blockZ);
         return input < this.threshold ? this.ifBelow.sampleValue(context, blockX, blockY, blockZ) : this.ifAbove.sampleValue(context, blockX, blockY, blockZ);
      }
   }
}
