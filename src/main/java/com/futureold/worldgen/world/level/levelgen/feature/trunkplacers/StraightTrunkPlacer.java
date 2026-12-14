// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.ImmutableList;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiConsumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.ConstantInt;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.feature.TreeFeature;
import com.futureold.worldgen.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

public class StraightTrunkPlacer extends TrunkPlacer {
   public static final MapCodec<StraightTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
      i -> trunkPlacerParts(i)
         .and(IntProviders.POSITIVE_CODEC.optionalFieldOf("trunk_width", new ConstantInt(1)).forGetter(c -> c.trunkWidth))
         .apply(i, StraightTrunkPlacer::new)
   );
   private final IntProvider trunkWidth;

   public StraightTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
      super(baseHeight, heightRandA, heightRandB);
      this.trunkWidth = new ConstantInt(1);
   }

   public StraightTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB, final IntProvider trunkWidth) {
      super(baseHeight, heightRandA, heightRandB);
      this.trunkWidth = trunkWidth;
   }

   @Override
   protected TrunkPlacerType<?> type() {
      return TrunkPlacerType.STRAIGHT_TRUNK_PLACER;
   }

   @Override
   public List<FoliagePlacer.FoliageAttachment> placeTrunk(
      final WorldGenLevel level,
      final BiConsumer<BlockPos, BlockState> trunkSetter,
      final RandomSource random,
      final int treeHeight,
      final BlockPos origin,
      final TreeFeature tree
   ) {
      int trunkWidth = this.trunkWidth.sample(random);
      int distToNorthWestCorner = (trunkWidth - 1) / 2;
      int distToSouthEastCorner = trunkWidth / 2;
      BlockPos northWestCorner = origin.relative(Direction.NORTH, distToNorthWestCorner).relative(Direction.WEST, distToNorthWestCorner);
      BlockPos southEastCorner = origin.relative(Direction.SOUTH, distToSouthEastCorner).relative(Direction.EAST, distToSouthEastCorner);

      for (BlockPos pos : BlockPos.betweenClosed(northWestCorner, southEastCorner)) {
         placeBelowTrunkBlock(level, trunkSetter, random, pos.below(), tree);
      }

      for (int y = 0; y < treeHeight; y++) {
         for (BlockPos pos : BlockPos.betweenClosed(northWestCorner, southEastCorner)) {
            this.placeLog(level, trunkSetter, random, pos.above(y), tree);
         }
      }

      return ImmutableList.of(new FoliagePlacer.FoliageAttachment(northWestCorner.above(treeHeight), 0, trunkWidth, trunkWidth));
   }
}
