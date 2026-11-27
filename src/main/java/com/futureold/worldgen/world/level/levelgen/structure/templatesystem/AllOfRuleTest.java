// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.AllOfRuleTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class AllOfRuleTest extends RuleTest {
   public static final MapCodec<AllOfRuleTest> CODEC = RuleTest.CODEC.listOf().fieldOf("rules").xmap(AllOfRuleTest::new, t -> t.rules);
   private final List<RuleTest> rules;

   public AllOfRuleTest(final List<RuleTest> rules) {
      this.rules = rules;
   }

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      for (RuleTest rule : this.rules) {
         if (!rule.test(blockState, pos, random)) {
            return false;
         }
      }

      return true;
   }

   @Override
   protected RuleTestType<?> getType() {
      return RuleTestType.ALL_OF_TEST;
   }
}
