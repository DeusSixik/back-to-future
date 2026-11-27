// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.UnderwaterMagmaFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.Column;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public record UnderwaterMagmaFeature(int floorSearchRange, int placementRadiusAroundFloor, float placementProbabilityPerValidPosition) implements Feature {
   public static final MapCodec<UnderwaterMagmaFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.intRange(0, 512).fieldOf("floor_search_range").forGetter(UnderwaterMagmaFeature::floorSearchRange),
            Codec.intRange(0, 64).fieldOf("placement_radius_around_floor").forGetter(UnderwaterMagmaFeature::placementRadiusAroundFloor),
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("placement_probability_per_valid_position")
               .forGetter(UnderwaterMagmaFeature::placementProbabilityPerValidPosition)
         )
         .apply(i, UnderwaterMagmaFeature::new)
   );

   @Override
   public MapCodec<UnderwaterMagmaFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      OptionalInt floorY = this.getFloorY(level, origin);
      if (floorY.isEmpty()) {
         return false;
      }

      BlockPos floorPos = origin.atY(floorY.getAsInt());
      Vec3i radius = new Vec3i(this.placementRadiusAroundFloor, this.placementRadiusAroundFloor, this.placementRadiusAroundFloor);
      BoundingBox bounds = BoundingBox.fromCorners(floorPos.subtract(radius), floorPos.offset(radius));
      return BlockPos.betweenClosedStream(bounds)
            .filter(pos -> random.nextFloat() < this.placementProbabilityPerValidPosition)
            .filter(pos -> this.isValidPlacement(level, pos))
            .mapToInt(pos -> {
               level.setBlock(pos, Blocks.MAGMA_BLOCK.defaultBlockState(), 2);
               return 1;
            })
            .sum()
         > 0;
   }

   private OptionalInt getFloorY(final WorldGenLevel level, final BlockPos origin) {
      Predicate<BlockState> insideColumn = state -> state.is(Blocks.WATER);
      Predicate<BlockState> validEdge = state -> !state.is(Blocks.WATER);
      Optional<Column> waterColumn = Column.scan(level, origin, this.floorSearchRange, insideColumn, validEdge);
      return waterColumn.map(Column::getFloor).orElseGet(OptionalInt::empty);
   }

   private boolean isValidPlacement(final WorldGenLevel level, final BlockPos pos) {
      if (!isWaterOrAir(level.getBlockState(pos)) && !this.isVisibleFromOutside(level, pos.below(), Direction.UP)) {
         for (Direction neighbourDir : Direction.Plane.HORIZONTAL) {
            if (this.isVisibleFromOutside(level, pos.relative(neighbourDir), neighbourDir.getOpposite())) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isWaterOrAir(final BlockState state) {
      return state.is(Blocks.WATER) || state.isAir();
   }

   private boolean isVisibleFromOutside(final LevelAccessor level, final BlockPos pos, final Direction coveredDirection) {
      BlockState state = level.getBlockState(pos);
      VoxelShape faceOcclusionShape = state.getFaceOcclusionShape(coveredDirection);
      return faceOcclusionShape == Shapes.empty() || !Block.isShapeFullBlock(faceOcclusionShape);
   }
}
