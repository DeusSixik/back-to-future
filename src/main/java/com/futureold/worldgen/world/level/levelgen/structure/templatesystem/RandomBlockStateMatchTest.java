// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockStateMatchTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.state.BlockState;

public record RandomBlockStateMatchTest(BlockState blockState, float probability) implements RuleTest {
   public static final MapCodec<RandomBlockStateMatchTest> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(BlockState.CODEC.fieldOf("block_state").forGetter(t -> t.blockState), Codec.FLOAT.fieldOf("probability").forGetter(t -> t.probability))
         .apply(i, RandomBlockStateMatchTest::new)
   );

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      return blockState == this.blockState && random.nextFloat() < this.probability;
   }

   @Override
   public MapCodec<RandomBlockStateMatchTest> codec() {
      return CODEC;
   }
}
