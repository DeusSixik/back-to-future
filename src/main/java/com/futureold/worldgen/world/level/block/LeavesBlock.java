// Ported from Minecraft 26.3: net.minecraft.world.level.block.LeavesBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.OptionalInt;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class LeavesBlock extends Block implements SimpleWaterloggedBlock {
   public static final int DECAY_DISTANCE = 7;
   public static final IntegerProperty DISTANCE = BlockStateProperties.DISTANCE;
   public static final BooleanProperty PERSISTENT = BlockStateProperties.PERSISTENT;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final int TICK_DELAY = 1;
   private static volatile boolean cutoutLeaves = true;

   public LeavesBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(DISTANCE, 7).setValue(PERSISTENT, false).setValue(WATERLOGGED, false));
   }

   @Override
   protected boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
      return !cutoutLeaves && neighborState.getBlock() instanceof LeavesBlock ? true : super.skipRendering(state, neighborState, direction);
   }

   public static void setCutoutLeaves(final boolean cutoutLeaves) {
      LeavesBlock.cutoutLeaves = cutoutLeaves;
   }

   @Override
   protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return Shapes.empty();
   }

   @Override
   protected boolean isRandomlyTicking(final BlockState state) {
      return state.getValue(DISTANCE) == 7 && !state.getValue(PERSISTENT);
   }

   protected boolean decaying(final BlockState state) {
      return !state.getValue(PERSISTENT) && state.getValue(DISTANCE) == 7;
   }

   @Override
   protected int getLightDampening(final BlockState state) {
      return 1;
   }

   @Override
   protected BlockState updateShape(
      final BlockState state,
      final LevelReader level,
      final ScheduledTickAccess ticks,
      final BlockPos pos,
      final Direction directionToNeighbour,
      final BlockPos neighbourPos,
      final BlockState neighbourState,
      final RandomSource random
   ) {
      if (state.getValue(WATERLOGGED)) {
         ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      int distanceFromNeighbor = getDistanceAt(neighbourState) + 1;
      if (distanceFromNeighbor != 1 || state.getValue(DISTANCE) != distanceFromNeighbor) {
         ticks.scheduleTick(pos, this, 1);
      }

      return state;
   }

   private static BlockState updateDistance(final BlockState state, final LevelAccessor level, final BlockPos pos) {
      int newDistance = 7;
      BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();

      for (Direction direction : Direction.values()) {
         neighborPos.setWithOffset(pos, direction);
         newDistance = Math.min(newDistance, getDistanceAt(level.getBlockState(neighborPos)) + 1);
         if (newDistance == 1) {
            break;
         }
      }

      return state.setValue(DISTANCE, newDistance);
   }

   private static int getDistanceAt(final BlockState state) {
      return getOptionalDistanceAt(state).orElse(7);
   }

   public static OptionalInt getOptionalDistanceAt(final BlockState state) {
      if (state.is(BlockTags.PREVENTS_NEARBY_LEAF_DECAY)) {
         return OptionalInt.of(0);
      } else {
         return state.hasProperty(DISTANCE) ? OptionalInt.of(state.getValue(DISTANCE)) : OptionalInt.empty();
      }
   }

   @Override
   protected FluidState getFluidState(final BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(DISTANCE, PERSISTENT, WATERLOGGED);
   }
}
