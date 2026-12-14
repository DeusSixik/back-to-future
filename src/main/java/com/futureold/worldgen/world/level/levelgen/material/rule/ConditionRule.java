// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.material.rule.ConditionRule (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.rule;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;
import com.futureold.worldgen.world.level.levelgen.material.condition.ConditionEvaluator;
import com.futureold.worldgen.world.level.levelgen.material.condition.MaterialCondition;

public record ConditionRule(MaterialCondition ifTrue, MaterialRule thenRun) implements MaterialRule {
   public static final MapCodec<ConditionRule> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            MaterialCondition.CODEC.fieldOf("if_true").forGetter(ConditionRule::ifTrue),
            MaterialRule.CODEC.fieldOf("then_run").forGetter(ConditionRule::thenRun)
         )
         .apply(i, ConditionRule::new)
   );

   @Override
   public MapCodec<ConditionRule> codec() {
      return CODEC;
   }

   @Override
   public RuleEvaluator compile(final MaterialRuleContext context) {
      ConditionEvaluator ifTrue = this.ifTrue.compile(context);
      RuleEvaluator thenRun = this.thenRun.compile(context);
      return (blockX, blockY, blockZ) -> !ifTrue.test() ? null : thenRun.tryApply(blockX, blockY, blockZ);
   }
}
