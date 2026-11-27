// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.Codec;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockState;

public abstract class RuleTest {
   public static final Codec<RuleTest> CODEC = BuiltInRegistries.RULE_TEST.byNameCodec().dispatch("predicate_type", RuleTest::getType, RuleTestType::codec);

   public boolean testAgainstWorldState(final LevelReader level, final BlockPos pos, final RandomSource random) {
      return this.test(level.getBlockState(pos), pos, random);
   }

   public abstract boolean test(BlockState state, final BlockPos pos, RandomSource random);

   protected abstract RuleTestType<?> getType();

   public static RuleTest allOf(final List<RuleTest> predicates) {
      return new AllOfRuleTest(predicates);
   }

   public static RuleTest allOf(final RuleTest... predicates) {
      return allOf(List.of(predicates));
   }

   public static RuleTest anyOf(final List<RuleTest> predicates) {
      return new AnyOfRuleTest(predicates);
   }

   public static RuleTest anyOf(final RuleTest... predicates) {
      return anyOf(List.of(predicates));
   }

   public static RuleTest not(final RuleTest predicate) {
      return new NotRuleTest(predicate);
   }

   public static RuleTest either(final RuleTest condition, final RuleTest ifTrue, final RuleTest ifFalse) {
      return anyOf(allOf(condition, ifTrue), allOf(not(condition), ifFalse));
   }
}
