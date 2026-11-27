// Ported from Minecraft 26.3: net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.AttachFace;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;

public abstract class FaceAttachedHorizontalDirectionalBlock extends HorizontalDirectionalBlock {
   public static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;

   protected FaceAttachedHorizontalDirectionalBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      return canAttach(level, pos, getConnectedDirection(state).getOpposite());
   }

   public static boolean canAttach(final LevelReader level, final BlockPos pos, final Direction direction) {
      BlockPos relative = pos.relative(direction);
      return level.getBlockState(relative).isFaceSturdy(level, relative, direction.getOpposite());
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
      return getConnectedDirection(state).getOpposite() == directionToNeighbour && !state.canSurvive(level, pos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   protected static Direction getConnectedDirection(final BlockState state) {
      return switch ((AttachFace)state.getValue(FACE)) {
         case CEILING -> Direction.DOWN;
         case FLOOR -> Direction.UP;
         default -> (Direction)state.getValue(FACING);
      };
   }
}
