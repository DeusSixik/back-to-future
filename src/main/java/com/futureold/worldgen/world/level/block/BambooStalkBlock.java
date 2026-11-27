// Ported from Minecraft 26.3: net.minecraft.world.level.block.BambooStalkBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BambooLeaves;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class BambooStalkBlock extends Block implements BonemealableBlock {
   private static final VoxelShape SHAPE_SMALL = Block.column(6.0, 0.0, 16.0);
   private static final VoxelShape SHAPE_LARGE = Block.column(10.0, 0.0, 16.0);
   private static final VoxelShape SHAPE_COLLISION = Block.column(3.0, 0.0, 16.0);
   public static final IntegerProperty AGE = BlockStateProperties.AGE_1;
   public static final EnumProperty<BambooLeaves> LEAVES = BlockStateProperties.BAMBOO_LEAVES;
   public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
   public static final int MAX_HEIGHT = 16;
   public static final int STAGE_GROWING = 0;
   public static final int STAGE_DONE_GROWING = 1;
   public static final int AGE_THIN_BAMBOO = 0;
   public static final int AGE_THICK_BAMBOO = 1;

   public BambooStalkBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(LEAVES, BambooLeaves.NONE).setValue(STAGE, 0));
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(AGE, LEAVES, STAGE);
   }

   @Override
   protected boolean propagatesSkylightDown(final BlockState state) {
      return true;
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      VoxelShape shape = state.getValue(LEAVES) == BambooLeaves.LARGE ? SHAPE_LARGE : SHAPE_SMALL;
      return shape.move(state.getOffset(pos));
   }

   @Override
   protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return SHAPE_COLLISION.move(state.getOffset(pos));
   }

   @Override
   protected boolean isCollisionShapeFullBlock(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return false;
   }

   @Override
   protected boolean isRandomlyTicking(final BlockState state) {
      return state.getValue(STAGE) == 0;
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      return level.getBlockState(pos.below()).is(BlockTags.SUPPORTS_BAMBOO);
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
      if (!state.canSurvive(level, pos)) {
         ticks.scheduleTick(pos, this, 1);
      }

      return directionToNeighbour == Direction.UP && neighbourState.is(Blocks.BAMBOO) && neighbourState.getValue(AGE) > state.getValue(AGE)
         ? state.cycle(AGE)
         : super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      int heightAbove = this.getHeightAboveUpToMax(level, pos);
      int heightBelow = this.getHeightBelowUpToMax(level, pos);
      BlockPos growthPos = pos.above(heightAbove + 1);
      return heightAbove + heightBelow + 1 < 16
         && level.getBlockState(pos.above(heightAbove)).getValue(STAGE) != 1
         && level.isInsideBuildHeight(growthPos)
         && level.isEmptyBlock(growthPos);
   }

   protected int getHeightAboveUpToMax(final BlockGetter level, final BlockPos pos) {
      int height = 0;

      while (height < 16 && level.getBlockState(pos.above(height + 1)).is(Blocks.BAMBOO)) {
         height++;
      }

      return height;
   }

   protected int getHeightBelowUpToMax(final BlockGetter level, final BlockPos pos) {
      int height = 0;

      while (height < 16 && level.getBlockState(pos.below(height + 1)).is(Blocks.BAMBOO)) {
         height++;
      }

      return height;
   }
}
