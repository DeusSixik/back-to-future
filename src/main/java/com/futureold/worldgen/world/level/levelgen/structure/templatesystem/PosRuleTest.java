// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.PosRuleTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.util.RandomSource;

public abstract class PosRuleTest {
   public static final Codec<PosRuleTest> CODEC = BuiltInRegistries.POS_RULE_TEST
      .byNameCodec()
      .dispatch("predicate_type", PosRuleTest::getType, PosRuleTestType::codec);

   public abstract boolean test(final BlockPos inTemplatePos, BlockPos worldPos, BlockPos worldReference, RandomSource random);

   protected abstract PosRuleTestType<?> getType();
}
