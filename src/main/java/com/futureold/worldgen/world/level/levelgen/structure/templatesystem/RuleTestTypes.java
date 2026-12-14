// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.RuleTestTypes (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.WritableRegistry;

public class RuleTestTypes {
   public static void bootstrap(final WritableRegistry<MapCodec<? extends RuleTest>> registry) {
      Registry.register(registry, "all_of", AllOfRuleTest.CODEC);
      Registry.register(registry, "always_true", AlwaysTrueTest.CODEC);
      Registry.register(registry, "any_of", AnyOfRuleTest.CODEC);
      Registry.register(registry, "block_match", BlockMatchTest.CODEC);
      Registry.register(registry, "blockstate_match", BlockStateMatchTest.CODEC);
      Registry.register(registry, "height_match", HeightMatchTest.CODEC);
      Registry.register(registry, "not", NotRuleTest.CODEC);
      Registry.register(registry, "random_block_match", RandomBlockMatchTest.CODEC);
      Registry.register(registry, "random_blockstate_match", RandomBlockStateMatchTest.CODEC);
      Registry.register(registry, "tag_match", TagMatchTest.CODEC);
   }
}
