// Ported from Minecraft 26.3: net.minecraft.world.level.block.BubbleColumnBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.tags.FluidTags;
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
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class BubbleColumnBlock extends Block implements BucketPickup {
   public static final BooleanProperty DRAG_DOWN = BlockStateProperties.DRAG;
   private static final int CHECK_PERIOD = 5;

   public BubbleColumnBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(DRAG_DOWN, true));
   }

   @Override
   protected FluidState getFluidState(final BlockState state) {
      return Fluids.WATER.getSource(false);
   }

   public static void updateColumn(final Block bubbleColumn, final LevelAccessor level, final BlockPos occupyAt, final BlockState belowState) {
      updateColumn(bubbleColumn, level, occupyAt, level.getBlockState(occupyAt), belowState);
   }

   public static void updateColumn(
      final Block bubbleColumn, final LevelAccessor level, final BlockPos occupyAt, final BlockState occupyState, final BlockState belowState
   ) {
      if (canOccupy(bubbleColumn, occupyState)) {
         BlockState columnState = getColumnState(bubbleColumn, belowState, occupyState);
         level.setBlock(occupyAt, columnState, 2);
         BlockPos.MutableBlockPos pos = occupyAt.mutable().move(Direction.UP);

         while (canOccupy(bubbleColumn, level.getBlockState(pos))) {
            if (!level.setBlock(pos, columnState, 2)) {
               return;
            }

            pos.move(Direction.UP);
         }
      }
   }

   private static boolean canOccupy(final Block bubbleColumn, final BlockState occupyState) {
      if (occupyState.is(bubbleColumn)) {
         return true;
      }

      FluidState occupyFluid = occupyState.getFluidState();
      return occupyFluid.is(FluidTags.BUBBLE_COLUMN_CAN_OCCUPY)
         && occupyState.getBlock() instanceof LiquidBlock
         && occupyFluid.isSource()
         && occupyFluid.getAmount() >= 8;
   }

   private static BlockState getColumnState(final Block bubbleColumn, final BlockState belowState, final BlockState occupyState) {
      if (belowState.is(bubbleColumn)) {
         return belowState;
      } else if (belowState.is(BlockTags.ENABLES_BUBBLE_COLUMN_PUSH_UP)) {
         return bubbleColumn.defaultBlockState().setValue(DRAG_DOWN, false);
      } else if (belowState.is(BlockTags.ENABLES_BUBBLE_COLUMN_DRAG_DOWN)) {
         return bubbleColumn.defaultBlockState().setValue(DRAG_DOWN, true);
      } else {
         return occupyState.is(bubbleColumn) ? Blocks.WATER.defaultBlockState() : occupyState;
      }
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
      ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      if (!state.canSurvive(level, pos)
         || directionToNeighbour == Direction.DOWN
         || directionToNeighbour == Direction.UP && !neighbourState.is(this) && canOccupy(this, neighbourState)) {
         ticks.scheduleTick(pos, this, 5);
      }

      return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockState belowState = level.getBlockState(pos.below());
      return belowState.is(this) || belowState.is(BlockTags.ENABLES_BUBBLE_COLUMN_PUSH_UP) || belowState.is(BlockTags.ENABLES_BUBBLE_COLUMN_DRAG_DOWN);
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return Shapes.empty();
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(DRAG_DOWN);
   }
}
