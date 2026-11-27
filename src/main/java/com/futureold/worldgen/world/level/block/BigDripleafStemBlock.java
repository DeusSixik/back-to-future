// Ported from Minecraft 26.3: net.minecraft.world.level.block.BigDripleafStemBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.Map;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.BlockUtil;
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

public class BigDripleafStemBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock, BonemealableBlock {
   private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Block.column(6.0, 0.0, 16.0).move(0.0, 0.0, 0.25).optimize());

   protected BigDripleafStemBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false).setValue(FACING, Direction.NORTH));
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPES.get(state.getValue(FACING));
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(WATERLOGGED, FACING);
   }

   @Override
   protected FluidState getFluidState(final BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockPos belowPos = pos.below();
      BlockState belowState = level.getBlockState(belowPos);
      BlockState aboveState = level.getBlockState(pos.above());
      return (belowState.is(this) || belowState.is(BlockTags.SUPPORTS_BIG_DRIPLEAF)) && (aboveState.is(this) || aboveState.is(Blocks.BIG_DRIPLEAF));
   }

   protected static boolean place(final LevelAccessor level, final BlockPos pos, final FluidState fluidState, final Direction facing) {
      BlockState newState = Blocks.BIG_DRIPLEAF_STEM
         .defaultBlockState()
         .setValue(WATERLOGGED, fluidState.isSourceOfType(Fluids.WATER))
         .setValue(FACING, facing);
      return level.setBlockAndUpdate(pos, newState);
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
      if ((directionToNeighbour == Direction.DOWN || directionToNeighbour == Direction.UP) && !state.canSurvive(level, pos)) {
         ticks.scheduleTick(pos, this, 1);
      }

      if (state.getValue(WATERLOGGED)) {
         ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      Optional<BlockPos> headPos = BlockUtil.getTopConnectedBlock(level, pos, state.getBlock(), Direction.UP, Blocks.BIG_DRIPLEAF);
      return headPos.filter(blockPos -> BigDripleafBlock.canPlaceAt(level, blockPos.above())).isPresent();
   }
}
