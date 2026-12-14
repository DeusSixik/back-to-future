// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockState;

public record AlwaysTrueTest() implements RuleTest {
   public static final MapCodec<AlwaysTrueTest> CODEC = MapCodec.unit(() -> AlwaysTrueTest.INSTANCE);
   public static final AlwaysTrueTest INSTANCE = new AlwaysTrueTest();

   @Override
   public boolean testAgainstWorldState(final LevelReader level, final BlockPos pos, final RandomSource random) {
      return true;
   }

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      return true;
   }

   @Override
   public MapCodec<AlwaysTrueTest> codec() {
      return CODEC;
   }
}
