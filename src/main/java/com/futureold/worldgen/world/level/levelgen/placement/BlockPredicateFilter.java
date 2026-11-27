// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.placement.BlockPredicateFilter (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.blockpredicates.BlockPredicate;

public record BlockPredicateFilter(BlockPredicate predicate) implements PlacementFilter {
   public static final MapCodec<BlockPredicateFilter> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(BlockPredicate.CODEC.fieldOf("predicate").forGetter(BlockPredicateFilter::predicate)).apply(i, BlockPredicateFilter::new)
   );

   public static BlockPredicateFilter forPredicate(final BlockPredicate predicate) {
      return new BlockPredicateFilter(predicate);
   }

   @Override
   public boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos origin) {
      return this.predicate.test(context.getLevel(), origin);
   }

   @Override
   public MapCodec<BlockPredicateFilter> codec() {
      return CODEC;
   }
}
