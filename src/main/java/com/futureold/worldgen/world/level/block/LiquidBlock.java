// Ported from Minecraft 26.3: net.minecraft.world.level.block.LiquidBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.List;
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
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.level.material.FlowingFluid;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class LiquidBlock extends Block implements BucketPickup {
   public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL;
   protected final FlowingFluid fluid;
   private final List<FluidState> stateCache;
   public static final ImmutableList<Direction> POSSIBLE_FLOW_DIRECTIONS = ImmutableList.of(
      Direction.DOWN, Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST
   );
   private static final int BUBBLE_COLUMN_CHECK_DELAY = 20;

   protected LiquidBlock(final FlowingFluid fluid, final BlockBehaviour.Properties properties) {
      super(properties);
      this.fluid = fluid;
      this.stateCache = Lists.newArrayList();
      this.stateCache.add(fluid.getSource(false));

      for (int level = 1; level < 8; level++) {
         this.stateCache.add(fluid.getFlowing(8 - level, false));
      }

      this.stateCache.add(fluid.getFlowing(8, true));
      this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 0));
   }

   @Override
   protected boolean isRandomlyTicking(final BlockState state) {
      return state.getFluidState().isRandomlyTicking();
   }

   @Override
   protected boolean propagatesSkylightDown(final BlockState state) {
      return false;
   }

   @Override
   protected FluidState getFluidState(final BlockState state) {
      int level = state.getValue(LEVEL);
      return this.stateCache.get(Math.min(level, 8));
   }

   @Override
   protected boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
      return neighborState.getFluidState().getType().isSame(this.fluid);
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return Shapes.empty();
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
      if (state.getFluidState().isSource() || neighbourState.getFluidState().isSource()) {
         ticks.scheduleTick(pos, state.getFluidState().getType(), this.fluid.getTickDelay(level));
      }

      if (directionToNeighbour == Direction.DOWN && shouldBubbleColumnOccupy(state)) {
         this.tryScheduleBubbleBlockColumn(ticks, pos, neighbourState);
      }

      return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   private static boolean shouldBubbleColumnOccupy(final BlockState state) {
      return state.getFluidState().is(FluidTags.BUBBLE_COLUMN_CAN_OCCUPY) && state.getFluidState().isSource() && state.getFluidState().isFull();
   }

   private void tryScheduleBubbleBlockColumn(final ScheduledTickAccess ticks, final BlockPos pos, final BlockState stateBelow) {
      if (stateBelow.is(BlockTags.ENABLES_BUBBLE_COLUMN_DRAG_DOWN) || stateBelow.is(BlockTags.ENABLES_BUBBLE_COLUMN_PUSH_UP)) {
         ticks.scheduleTick(pos, this, 20);
      }
   }

   private void fizz(final LevelAccessor level, final BlockPos pos) {
      level.levelEvent(1501, pos, 0);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(LEVEL);
   }
}
