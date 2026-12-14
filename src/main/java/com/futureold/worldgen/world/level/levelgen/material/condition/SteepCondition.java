// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.material.condition.SteepCondition (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.condition;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public enum SteepCondition implements MaterialCondition {
   INSTANCE;

   public static final MapCodec<SteepCondition> CODEC = MapCodec.unit(INSTANCE);

   @Override
   public MapCodec<SteepCondition> codec() {
      return CODEC;
   }

   @Override
   public ConditionEvaluator compile(final MaterialRuleContext context) {
      return new MaterialRuleContext.LazyXZCondition(context) {
         @Override
         protected boolean compute() {
            return this.context.surfaceGradientX() <= -4 || this.context.surfaceGradientZ() >= 4;
         }
      };
   }
}
