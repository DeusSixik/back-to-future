// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.AnyOfRuleTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.state.BlockState;

public record AnyOfRuleTest(List<RuleTest> rules) implements RuleTest {
   public static final MapCodec<AnyOfRuleTest> CODEC = RuleTest.CODEC.listOf().fieldOf("rules").xmap(AnyOfRuleTest::new, t -> t.rules);

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      for (RuleTest rule : this.rules) {
         if (rule.test(blockState, pos, random)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public MapCodec<AnyOfRuleTest> codec() {
      return CODEC;
   }
}
