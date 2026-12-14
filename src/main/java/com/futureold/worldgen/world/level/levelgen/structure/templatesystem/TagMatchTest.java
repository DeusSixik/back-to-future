// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.tags.TagKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;

public record TagMatchTest(TagKey<Block> tag) implements RuleTest {
   public static final MapCodec<TagMatchTest> CODEC = TagKey.codec(Registries.BLOCK).fieldOf("tag").xmap(TagMatchTest::new, t -> t.tag);

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      return blockState.is(this.tag);
   }

   @Override
   public MapCodec<TagMatchTest> codec() {
      return CODEC;
   }
}
