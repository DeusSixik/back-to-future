// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.tags.TagKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class TagMatchTest extends RuleTest {
   public static final MapCodec<TagMatchTest> CODEC = TagKey.codec(Registries.BLOCK).fieldOf("tag").xmap(TagMatchTest::new, t -> t.tag);
   private final TagKey<Block> tag;

   public TagMatchTest(final TagKey<Block> tag) {
      this.tag = tag;
   }

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      return blockState.is(this.tag);
   }

   @Override
   protected RuleTestType<?> getType() {
      return RuleTestType.TAG_TEST;
   }
}
