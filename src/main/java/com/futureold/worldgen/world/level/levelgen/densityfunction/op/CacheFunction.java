// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.densityfunction.op.CacheFunction (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.densityfunction.op;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.Interval;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunction;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensitySampler;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DfRewriteRule;

public record CacheFunction(DensityFunction input) implements DensityFunction {
   public static final MapCodec<CacheFunction> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(DensityFunction.CODEC.fieldOf("input").forGetter(CacheFunction::input)).apply(i, CacheFunction::new)
   );

   @Override
   public DensitySampler compileSampler(final DensityFunction.CompileContext context) {
      throw new IllegalStateException("Cannot compile cache before it has been deduplicated");
   }

   @Override
   public DensityFunction rewriteChildren(final DfRewriteRule rule) {
      DensityFunction input = rule.rewrite(this.input);
      return input == this.input ? this : new CacheFunction(input);
   }

   @Override
   public Interval range() {
      return this.input.range();
   }

   @Override
   public @DensityFunction.Axes int domainAxes() {
      return this.input.domainAxes();
   }

   @Override
   public MapCodec<CacheFunction> codec() {
      return CODEC;
   }
}
