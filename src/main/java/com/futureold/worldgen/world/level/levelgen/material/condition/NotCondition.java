// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.material.condition.NotCondition (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.condition;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public record NotCondition(MaterialCondition target) implements MaterialCondition {
   public static final MapCodec<NotCondition> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(MaterialCondition.CODEC.fieldOf("invert").forGetter(NotCondition::target)).apply(i, NotCondition::new)
   );

   @Override
   public MapCodec<NotCondition> codec() {
      return CODEC;
   }

   @Override
   public ConditionEvaluator compile(final MaterialRuleContext context) {
      ConditionEvaluator target = this.target.compile(context);
      return () -> !target.test();
   }
}
