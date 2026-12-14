// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.material.condition.NoiseThresholdCondition (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.condition;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.function.DoubleSupplier;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;
import com.futureold.worldgen.world.level.levelgen.synth.NormalNoise;

public record NoiseThresholdCondition(ResourceKey<NormalNoise> noise, double minThreshold, double maxThreshold, boolean is3d) implements MaterialCondition {
   public static final MapCodec<NoiseThresholdCondition> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            ResourceKey.codec(Registries.NOISE).fieldOf("noise").forGetter(NoiseThresholdCondition::noise),
            Codec.DOUBLE.fieldOf("min_threshold").forGetter(NoiseThresholdCondition::minThreshold),
            Codec.DOUBLE.fieldOf("max_threshold").forGetter(NoiseThresholdCondition::maxThreshold),
            Codec.BOOL.optionalFieldOf("is_3d", false).forGetter(NoiseThresholdCondition::is3d)
         )
         .apply(i, NoiseThresholdCondition::new)
   );

   @Override
   public MapCodec<NoiseThresholdCondition> codec() {
      return CODEC;
   }

   @Override
   public ConditionEvaluator compile(final MaterialRuleContext ruleContext) {
      DoubleSupplier noise = ruleContext.getNoiseSampler(this.noise, this.is3d);
      return () -> {
         double value = noise.getAsDouble();
         return value >= this.minThreshold && value <= this.maxThreshold;
      };
   }
}
