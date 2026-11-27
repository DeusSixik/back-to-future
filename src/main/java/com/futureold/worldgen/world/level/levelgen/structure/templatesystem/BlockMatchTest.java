// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class BlockMatchTest extends RuleTest {
   public static final MapCodec<BlockMatchTest> CODEC = BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").xmap(BlockMatchTest::new, t -> t.block);
   private final Block block;

   public BlockMatchTest(final Block block) {
      this.block = block;
   }

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      return blockState.is(this.block);
   }

   @Override
   protected RuleTestType<?> getType() {
      return RuleTestType.BLOCK_TEST;
   }
}
