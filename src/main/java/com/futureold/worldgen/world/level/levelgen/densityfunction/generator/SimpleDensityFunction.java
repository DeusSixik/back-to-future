// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.densityfunction.generator.SimpleDensityFunction (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.densityfunction.generator;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.util.Interval;
import com.futureold.worldgen.world.level.levelgen.Beardifier;
import com.futureold.worldgen.world.level.levelgen.blending.Blender;
import com.futureold.worldgen.world.level.levelgen.densityfunction.ContextBoundSampler;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunction;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensitySampler;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DfRewriteRule;

public enum SimpleDensityFunction implements DensityFunction {
   BLEND_ALPHA("blend_alpha"),
   BLEND_OFFSET("blend_offset"),
   BEARDIFIER("beardifier");

   private final String id;
   private final MapCodec<SimpleDensityFunction> codec = MapCodec.unit(this);

   SimpleDensityFunction(final String id) {
      this.id = id;
   }

   @Override
   public DensitySampler compileSampler(final DensityFunction.CompileContext context) {
      return switch (this) {
         case BLEND_ALPHA -> new ContextBoundSampler(Blender.ALPHA_KEY, new ConstantFunction.Sampler(1.0F));
         case BLEND_OFFSET -> new ContextBoundSampler(Blender.OFFSET_KEY, new ConstantFunction.Sampler(0.0F));
         case BEARDIFIER -> new ContextBoundSampler(Beardifier.CONTEXT_KEY, new ConstantFunction.Sampler(0.0F));
      };
   }

   @Override
   public DensityFunction rewriteChildren(final DfRewriteRule rule) {
      return this;
   }

   @Override
   public Interval range() {
      return switch (this) {
         case BLEND_ALPHA -> Interval.of(0.0F, 1.0F);
         case BLEND_OFFSET -> Interval.INFINITE;
         case BEARDIFIER -> Beardifier.RANGE;
      };
   }

   @Override
   public @DensityFunction.Axes int domainAxes() {
      return switch (this) {
         case BLEND_ALPHA, BLEND_OFFSET -> 5;
         case BEARDIFIER -> 7;
      };
   }

   public String id() {
      return this.id;
   }

   @Override
   public MapCodec<SimpleDensityFunction> codec() {
      return this.codec;
   }
}
