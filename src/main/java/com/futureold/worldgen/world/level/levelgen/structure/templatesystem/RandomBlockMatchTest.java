// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;

public record RandomBlockMatchTest(Block block, float probability) implements RuleTest {
   public static final MapCodec<RandomBlockMatchTest> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(t -> t.block), Codec.FLOAT.fieldOf("probability").forGetter(t -> t.probability)
         )
         .apply(i, RandomBlockMatchTest::new)
   );

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      return blockState.is(this.block) && random.nextFloat() < this.probability;
   }

   @Override
   public MapCodec<RandomBlockMatchTest> codec() {
      return CODEC;
   }
}
