// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.WaterloggedVegetationPatchFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import com.futureold.worldgen.world.level.levelgen.placement.CaveSurface;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;

public class WaterloggedVegetationPatchFeature extends VegetationPatchFeature {
   public static final MapCodec<WaterloggedVegetationPatchFeature> CODEC = makeCodec(WaterloggedVegetationPatchFeature::new);

   public WaterloggedVegetationPatchFeature(
      final HolderSet<Block> replaceable,
      final Holder<BlockStateProvider> groundState,
      final Holder<PlacedFeature> vegetationFeature,
      final CaveSurface surface,
      final IntProvider depth,
      final float extraBottomBlockChance,
      final int verticalRange,
      final float vegetationChance,
      final IntProvider xzRadius,
      final float extraEdgeColumnChance
   ) {
      super(
         replaceable, groundState, vegetationFeature, surface, depth, extraBottomBlockChance, verticalRange, vegetationChance, xzRadius, extraEdgeColumnChance
      );
   }

   @Override
   public MapCodec<WaterloggedVegetationPatchFeature> codec() {
      return CODEC;
   }

   @Override
   public Set<BlockPos> placeGroundPatch(
      final WorldGenLevel level,
      final RandomSource random,
      final BlockPos origin,
      final Predicate<BlockState> replaceable,
      final int xRadius,
      final int zRadius
   ) {
      Set<BlockPos> surface = super.placeGroundPatch(level, random, origin, replaceable, xRadius, zRadius);
      Set<BlockPos> waterSurface = new HashSet<>();
      BlockPos.MutableBlockPos testPos = new BlockPos.MutableBlockPos();

      for (BlockPos surfacePos : surface) {
         if (!isExposed(level, surface, surfacePos, testPos)) {
            waterSurface.add(surfacePos);
         }
      }

      for (BlockPos surfacePos : waterSurface) {
         level.setBlock(surfacePos, Blocks.WATER.defaultBlockState(), 2);
      }

      return waterSurface;
   }

   private static boolean isExposed(final WorldGenLevel level, final Set<BlockPos> surface, final BlockPos pos, final BlockPos.MutableBlockPos testPos) {
      return isExposedDirection(level, pos, testPos, Direction.NORTH)
         || isExposedDirection(level, pos, testPos, Direction.EAST)
         || isExposedDirection(level, pos, testPos, Direction.SOUTH)
         || isExposedDirection(level, pos, testPos, Direction.WEST)
         || isExposedDirection(level, pos, testPos, Direction.DOWN);
   }

   private static boolean isExposedDirection(final WorldGenLevel level, final BlockPos pos, final BlockPos.MutableBlockPos testPos, final Direction direction) {
      testPos.setWithOffset(pos, direction);
      return !level.getBlockState(testPos).isFaceSturdy(level, testPos, direction.getOpposite());
   }

   @Override
   protected boolean placeVegetation(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos placementPos) {
      if (super.placeVegetation(level, generator, random, placementPos.below())) {
         BlockState placed = level.getBlockState(placementPos);
         if (placed.hasProperty(BlockStateProperties.WATERLOGGED) && !placed.getValue(BlockStateProperties.WATERLOGGED)) {
            level.setBlock(placementPos, placed.setValue(BlockStateProperties.WATERLOGGED, true), 2);
         }

         return true;
      } else {
         return false;
      }
   }
}
