// Ported from Minecraft 26.4: net.minecraft.world.level.block.SculkShriekerBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.world.level.BlockGetter;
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
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class SculkShriekerBlock extends DropExperienceEntityBlock implements SimpleWaterloggedBlock {
   public static final BooleanProperty SHRIEKING = BlockStateProperties.SHRIEKING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty CAN_SUMMON = BlockStateProperties.CAN_SUMMON;
   private static final VoxelShape SHAPE_COLLISION = Block.column(16.0, 0.0, 8.0);
   public static final double TOP_Y = SHAPE_COLLISION.max(Direction.Axis.Y);

   public SculkShriekerBlock(final IntProvider xpRange, final BlockBehaviour.Properties properties) {
      super(xpRange, properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(SHRIEKING, false).setValue(WATERLOGGED, false).setValue(CAN_SUMMON, false));
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(SHRIEKING);
      builder.add(WATERLOGGED);
      builder.add(CAN_SUMMON);
   }

   @Override
   protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPE_COLLISION;
   }

   @Override
   protected VoxelShape getOcclusionShape(final BlockState state) {
      return SHAPE_COLLISION;
   }

   @Override
   protected boolean useShapeForLightOcclusion(final BlockState state) {
      return true;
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

      return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   @Override
   protected FluidState getFluidState(final BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
   }
}
