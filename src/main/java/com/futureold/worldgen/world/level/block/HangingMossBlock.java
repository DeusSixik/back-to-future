// Ported from Minecraft 26.3: net.minecraft.world.level.block.HangingMossBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class HangingMossBlock extends Block implements BonemealableBlock {
   private static final VoxelShape SHAPE_BASE = Block.column(14.0, 0.0, 16.0);
   private static final VoxelShape SHAPE_TIP = Block.column(14.0, 2.0, 16.0);
   public static final BooleanProperty TIP = BlockStateProperties.TIP;

   public HangingMossBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(TIP, true));
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return state.getValue(TIP) ? SHAPE_TIP : SHAPE_BASE;
   }

   @Override
   protected boolean propagatesSkylightDown(final BlockState state) {
      return true;
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      return this.canStayAtPosition(level, pos);
   }

   private boolean canStayAtPosition(final BlockGetter level, final BlockPos pos) {
      BlockPos neighbourPos = pos.relative(Direction.UP);
      BlockState blockState = level.getBlockState(neighbourPos);
      return MultifaceBlock.canAttachTo(level, Direction.UP, neighbourPos, blockState) || blockState.is(this);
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
      if (!this.canStayAtPosition(level, pos)) {
         ticks.scheduleTick(pos, this, 1);
      }

      return state.setValue(TIP, !level.getBlockState(pos.below()).is(this));
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(TIP);
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      BlockPos growPos = this.getTip(level, pos).below();
      return this.canGrowInto(level.getBlockState(growPos)) && level.isInsideBuildHeight(growPos);
   }

   private boolean canGrowInto(final BlockState state) {
      return state.isAir();
   }

   public BlockPos getTip(final BlockGetter level, final BlockPos pos) {
      BlockPos.MutableBlockPos forwardPos = pos.mutable();

      BlockState forwardState;
      do {
         forwardPos.move(Direction.DOWN);
         forwardState = level.getBlockState(forwardPos);
      } while (forwardState.is(this));

      return forwardPos.relative(Direction.UP).immutable();
   }
}
