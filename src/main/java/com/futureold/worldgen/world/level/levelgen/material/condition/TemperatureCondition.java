// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.material.condition.TemperatureCondition (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.condition;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public enum TemperatureCondition implements MaterialCondition {
   INSTANCE;

   public static final MapCodec<TemperatureCondition> CODEC = MapCodec.unit(INSTANCE);

   @Override
   public MapCodec<TemperatureCondition> codec() {
      return CODEC;
   }

   @Override
   public ConditionEvaluator compile(final MaterialRuleContext context) {
      return () -> context.getBiome().value().coldEnoughToSnow(context.blockPos(), context.getSeaLevel());
   }
}
