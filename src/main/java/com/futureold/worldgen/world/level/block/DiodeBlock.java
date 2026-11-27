// Ported from Minecraft 26.3: net.minecraft.world.level.block.DiodeBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public abstract class DiodeBlock extends HorizontalDirectionalBlock {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 2.0);

   protected DiodeBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPE;
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockPos belowPos = pos.below();
      return this.canSurviveOn(level, belowPos, level.getBlockState(belowPos));
   }

   protected boolean canSurviveOn(final LevelReader level, final BlockPos neightborPos, final BlockState neighborState) {
      return neighborState.isFaceSturdy(level, neightborPos, Direction.UP, SupportType.RIGID);
   }

   public boolean isLocked(final LevelReader level, final BlockPos pos, final BlockState state) {
      return false;
   }

   @Override
   protected boolean isSignalSource(final BlockState state) {
      return true;
   }

   @Override
   protected int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return state.getValue(POWERED) ? this.getOutputSignal(level, pos, state) : 0;
   }

   @Override
   protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
      return state.getSignal(level, pos, direction);
   }

   @Override
   protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
      return state.getValue(FACING) == direction ? this.ownSignal(state, level, pos) : 0;
   }

   protected boolean sideInputDiodesOnly() {
      return false;
   }

   protected int getOutputSignal(final BlockGetter level, final BlockPos pos, final BlockState state) {
      return 15;
   }

   public static boolean isDiode(final BlockState state) {
      return state.getBlock() instanceof DiodeBlock;
   }

   public boolean shouldPrioritize(final BlockGetter level, final BlockPos pos, final BlockState state) {
      Direction direction = state.getValue(FACING).getOpposite();
      BlockState oppositeState = level.getBlockState(pos.relative(direction));
      return isDiode(oppositeState) && oppositeState.getValue(FACING) != direction;
   }

   protected abstract int getDelay(BlockState state);
}
