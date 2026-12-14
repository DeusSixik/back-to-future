// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.material.condition.HoleCondition (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.condition;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public enum HoleCondition implements MaterialCondition {
   INSTANCE;

   public static final MapCodec<HoleCondition> CODEC = MapCodec.unit(INSTANCE);

   @Override
   public MapCodec<HoleCondition> codec() {
      return CODEC;
   }

   @Override
   public ConditionEvaluator compile(final MaterialRuleContext context) {
      return new MaterialRuleContext.LazyXZCondition(context) {
         @Override
         protected boolean compute() {
            return this.context.surfaceDepth() <= 0;
         }
      };
   }
}
