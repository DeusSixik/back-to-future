// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.material.condition.VerticalGradientCondition (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.condition;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.PositionalRandomFactory;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public record VerticalGradientCondition(Identifier randomName, VerticalAnchor trueAtAndBelow, VerticalAnchor falseAtAndAbove) implements MaterialCondition {
   public static final MapCodec<VerticalGradientCondition> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Identifier.CODEC.fieldOf("random_name").forGetter(VerticalGradientCondition::randomName),
            VerticalAnchor.CODEC.fieldOf("true_at_and_below").forGetter(VerticalGradientCondition::trueAtAndBelow),
            VerticalAnchor.CODEC.fieldOf("false_at_and_above").forGetter(VerticalGradientCondition::falseAtAndAbove)
         )
         .apply(i, VerticalGradientCondition::new)
   );

   @Override
   public MapCodec<VerticalGradientCondition> codec() {
      return CODEC;
   }

   @Override
   public ConditionEvaluator compile(final MaterialRuleContext ruleContext) {
      final int trueAtAndBelow = ruleContext.resolveAnchorY(this.trueAtAndBelow);
      final int falseAtAndAbove = ruleContext.resolveAnchorY(this.falseAtAndAbove);
      final PositionalRandomFactory randomFactory = ruleContext.getOrCreateRandomFactory(this.randomName);
      return new MaterialRuleContext.LazyYCondition(ruleContext) {
         @Override
         protected boolean compute() {
            int blockY = this.context.blockY();
            if (blockY <= trueAtAndBelow) {
               return true;
            }

            if (blockY >= falseAtAndAbove) {
               return false;
            }

            double probability = Mth.map(blockY, trueAtAndBelow, falseAtAndAbove, 1.0, 0.0);
            RandomSource random = randomFactory.at(this.context.blockX(), blockY, this.context.blockZ());
            return random.nextFloat() < probability;
         }
      };
   }
}
