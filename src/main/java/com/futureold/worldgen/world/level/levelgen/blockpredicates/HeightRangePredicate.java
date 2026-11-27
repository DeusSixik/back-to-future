// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.blockpredicates.HeightRangePredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;
import com.futureold.worldgen.world.level.levelgen.WorldGenerationContext;

public record HeightRangePredicate(VerticalAnchor minInclusive, VerticalAnchor maxInclusive) implements BlockPredicate {
   public static final MapCodec<HeightRangePredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(HeightRangePredicate::minInclusive),
            VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(HeightRangePredicate::maxInclusive)
         )
         .apply(i, HeightRangePredicate::new)
   );

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.HEIGHT_RANGE;
   }

   public boolean test(final LevelAccessor level, final BlockPos pos) {
      WorldGenerationContext context = WorldGenerationContext.of(level);
      int min = this.minInclusive.resolveY(context);
      int max = this.maxInclusive.resolveY(context);
      return pos.getY() >= min && pos.getY() <= max;
   }
}
