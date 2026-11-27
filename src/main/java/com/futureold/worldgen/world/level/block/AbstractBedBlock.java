// Ported from Minecraft 26.3: net.minecraft.world.level.block.AbstractBedBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BedPart;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import org.apache.commons.lang3.ArrayUtils;
import com.futureold.worldgen.annotations.Nullable;

public abstract class AbstractBedBlock extends HorizontalDirectionalBlock {
   public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
   public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;

   public AbstractBedBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(PART, BedPart.FOOT).setValue(OCCUPIED, false));
   }

   public static @Nullable Direction getBedOrientation(final BlockGetter level, final BlockPos pos) {
      BlockState blockState = level.getBlockState(pos);
      return blockState.getBlock() instanceof AbstractBedBlock ? blockState.getValue(FACING) : null;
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
      if (directionToNeighbour == getNeighbourDirection(state.getValue(PART), state.getValue(FACING))) {
         return neighbourState.is(this) && neighbourState.getValue(PART) != state.getValue(PART)
            ? state.setValue(OCCUPIED, neighbourState.getValue(OCCUPIED))
            : Blocks.AIR.defaultBlockState();
      } else {
         return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
      }
   }

   private static Direction getNeighbourDirection(final BedPart part, final Direction facing) {
      return part == BedPart.FOOT ? facing : facing.getOpposite();
   }

   public static Direction getConnectedDirection(final BlockState state) {
      Direction facing = state.getValue(FACING);
      return state.getValue(PART) == BedPart.HEAD ? facing.getOpposite() : facing;
   }

   private static boolean isBunkBed(final BlockGetter level, final BlockPos pos) {
      return level.getBlockState(pos.below()).getBlock() instanceof AbstractBedBlock;
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(FACING, PART, OCCUPIED);
   }

   @Override
   protected long getSeed(final BlockState state, final BlockPos pos) {
      BlockPos sourcePos = pos.relative(state.getValue(FACING), state.getValue(PART) == BedPart.HEAD ? 0 : 1);
      return Mth.getSeed(sourcePos.getX(), pos.getY(), sourcePos.getZ());
   }

   private static int[][] bedStandUpOffsets(final Direction forward, final Direction side) {
      return (int[][])ArrayUtils.addAll(bedSurroundStandUpOffsets(forward, side), bedAboveStandUpOffsets(forward));
   }

   private static int[][] bedSurroundStandUpOffsets(final Direction forward, final Direction side) {
      return new int[][]{
         {side.getStepX(), side.getStepZ()},
         {side.getStepX() - forward.getStepX(), side.getStepZ() - forward.getStepZ()},
         {side.getStepX() - forward.getStepX() * 2, side.getStepZ() - forward.getStepZ() * 2},
         {-forward.getStepX() * 2, -forward.getStepZ() * 2},
         {-side.getStepX() - forward.getStepX() * 2, -side.getStepZ() - forward.getStepZ() * 2},
         {-side.getStepX() - forward.getStepX(), -side.getStepZ() - forward.getStepZ()},
         {-side.getStepX(), -side.getStepZ()},
         {-side.getStepX() + forward.getStepX(), -side.getStepZ() + forward.getStepZ()},
         {forward.getStepX(), forward.getStepZ()},
         {side.getStepX() + forward.getStepX(), side.getStepZ() + forward.getStepZ()}
      };
   }

   private static int[][] bedAboveStandUpOffsets(final Direction forward) {
      return new int[][]{{0, 0}, {-forward.getStepX(), -forward.getStepZ()}};
   }
}
