// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.material.rule.BlockRule (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.material.rule;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRuleContext;

public record BlockRule(BlockState resultState) implements MaterialRule, RuleEvaluator {
   public static final MapCodec<BlockRule> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(BlockState.CODEC.fieldOf("result_state").forGetter(BlockRule::resultState)).apply(i, BlockRule::new)
   );

   @Override
   public MapCodec<BlockRule> codec() {
      return CODEC;
   }

   @Override
   public RuleEvaluator compile(final MaterialRuleContext context) {
      return this;
   }

   @Override
   public BlockState tryApply(final int blockX, final int blockY, final int blockZ) {
      return this.resultState;
   }
}
