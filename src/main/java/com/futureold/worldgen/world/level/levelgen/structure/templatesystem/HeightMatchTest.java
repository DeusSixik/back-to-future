// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.HeightMatchTest (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.dimension.DimensionType;

public class HeightMatchTest extends RuleTest {
   public static final MapCodec<HeightMatchTest> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Codec.INT.fieldOf("min_inclusive").forGetter(c -> c.minInclusive), Codec.INT.fieldOf("max_inclusive").forGetter(c -> c.maxInclusive))
         .apply(i, HeightMatchTest::new)
   );
   private final int minInclusive;
   private final int maxInclusive;

   public HeightMatchTest(final int minInclusive, final int maxInclusive) {
      this.minInclusive = minInclusive;
      this.maxInclusive = maxInclusive;
   }

   public static RuleTest min(final int minInclusive) {
      return new HeightMatchTest(minInclusive, DimensionType.MAX_Y);
   }

   public static RuleTest max(final int maxInclusive) {
      return new HeightMatchTest(DimensionType.MIN_Y, maxInclusive);
   }

   @Override
   public boolean test(final BlockState blockState, final BlockPos pos, final RandomSource random) {
      return this.minInclusive <= pos.getY() && pos.getY() <= this.maxInclusive;
   }

   @Override
   protected RuleTestType<?> getType() {
      return RuleTestType.HEIGHT_TEST;
   }
}
