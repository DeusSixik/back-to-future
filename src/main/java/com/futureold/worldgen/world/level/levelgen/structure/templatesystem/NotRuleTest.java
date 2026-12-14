// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.NotRuleTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.state.BlockState;

public record NotRuleTest(RuleTest rule) implements RuleTest {
   public static final MapCodec<NotRuleTest> CODEC = RuleTest.CODEC.fieldOf("rule").xmap(NotRuleTest::new, t -> t.rule);

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      return !this.rule.test(blockState, pos, random);
   }

   @Override
   public MapCodec<NotRuleTest> codec() {
      return CODEC;
   }
}
