// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.material.rule.SequenceRule (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.rule;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public record SequenceRule(List<MaterialRule> sequence) implements MaterialRule {
   public static final MapCodec<SequenceRule> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(MaterialRule.CODEC.listOf().fieldOf("sequence").forGetter(SequenceRule::sequence)).apply(i, SequenceRule::new)
   );

   @Override
   public MapCodec<SequenceRule> codec() {
      return CODEC;
   }

   @Override
   public RuleEvaluator compile(final MaterialRuleContext context) {
      if (this.sequence.size() == 1) {
         return this.sequence.getFirst().compile(context);
      }

      RuleEvaluator[] sequence = new RuleEvaluator[this.sequence.size()];

      for (int i = 0; i < sequence.length; i++) {
         sequence[i] = this.sequence.get(i).compile(context);
      }

      return (blockX, blockY, blockZ) -> {
         for (RuleEvaluator rule : sequence) {
            BlockState state = rule.tryApply(blockX, blockY, blockZ);
            if (state != null) {
               return state;
            }
         }

         return null;
      };
   }
}
