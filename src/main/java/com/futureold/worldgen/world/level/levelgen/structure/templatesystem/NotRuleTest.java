// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.NotRuleTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class NotRuleTest extends RuleTest {
   public static final MapCodec<NotRuleTest> CODEC = RuleTest.CODEC.fieldOf("rule").xmap(NotRuleTest::new, t -> t.rule);
   private final RuleTest rule;

   public NotRuleTest(final RuleTest rule) {
      this.rule = rule;
   }

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      return !this.rule.test(blockState, pos, random);
   }

   @Override
   protected RuleTestType<?> getType() {
      return RuleTestType.NOT_TEST;
   }
}
