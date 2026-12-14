// Ported from Minecraft 26.4: net.minecraft.world.level.block.BellBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.Map;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BellAttachType;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class BellBlock extends BaseEntityBlock {
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final EnumProperty<BellAttachType> ATTACHMENT = BlockStateProperties.BELL_ATTACHMENT;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private static final VoxelShape BELL_SHAPE = Shapes.or(Block.column(6.0, 6.0, 13.0), Block.column(8.0, 4.0, 6.0));
   private static final VoxelShape SHAPE_CEILING = Shapes.or(BELL_SHAPE, Block.column(2.0, 13.0, 16.0));
   private static final Map<Direction.Axis, VoxelShape> SHAPE_FLOOR = Shapes.rotateHorizontalAxis(Block.cube(16.0, 16.0, 8.0));
   private static final Map<Direction.Axis, VoxelShape> SHAPE_DOUBLE_WALL = Shapes.rotateHorizontalAxis(
      Shapes.or(BELL_SHAPE, Block.column(2.0, 16.0, 13.0, 15.0))
   );
   private static final Map<Direction, VoxelShape> SHAPE_SINGLE_WALL = Shapes.rotateHorizontal(Shapes.or(BELL_SHAPE, Block.boxZ(2.0, 13.0, 15.0, 0.0, 13.0)));
   public static final int EVENT_BELL_RING = 1;

   public BellBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(
         this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ATTACHMENT, BellAttachType.FLOOR).setValue(POWERED, false)
      );
   }

   private boolean isProperHit(final BlockState state, final Direction clickedDirection, final double clickY) {
      if (clickedDirection.getAxis() != Direction.Axis.Y && !(clickY > 0.8124F)) {
         Direction facing = state.getValue(FACING);
         BellAttachType attachType = state.getValue(ATTACHMENT);

         return switch (attachType) {
            case FLOOR -> facing.getAxis() == clickedDirection.getAxis();
            case SINGLE_WALL, DOUBLE_WALL -> facing.getAxis() != clickedDirection.getAxis();
            case CEILING -> true;
            default -> false;
         };
      } else {
         return false;
      }
   }

   private VoxelShape getVoxelShape(final BlockState state) {
      Direction facing = state.getValue(FACING);

      return switch ((BellAttachType)state.getValue(ATTACHMENT)) {
         case FLOOR -> (VoxelShape)SHAPE_FLOOR.get(facing.getAxis());
         case SINGLE_WALL -> (VoxelShape)SHAPE_SINGLE_WALL.get(facing);
         case DOUBLE_WALL -> (VoxelShape)SHAPE_DOUBLE_WALL.get(facing.getAxis());
         case CEILING -> SHAPE_CEILING;
      };
   }

   @Override
   protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return this.getVoxelShape(state);
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return this.getVoxelShape(state);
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
      BellAttachType attachment = state.getValue(ATTACHMENT);
      Direction connectedDirection = getConnectedDirection(state).getOpposite();
      if (connectedDirection == directionToNeighbour && !state.canSurvive(level, pos) && attachment != BellAttachType.DOUBLE_WALL) {
         return Blocks.AIR.defaultBlockState();
      }

      if (directionToNeighbour.getAxis() == state.getValue(FACING).getAxis()) {
         if (attachment == BellAttachType.DOUBLE_WALL && !neighbourState.isFaceSturdy(level, neighbourPos, directionToNeighbour)) {
            return state.setValue(ATTACHMENT, BellAttachType.SINGLE_WALL).setValue(FACING, directionToNeighbour.getOpposite());
         }

         if (attachment == BellAttachType.SINGLE_WALL
            && connectedDirection.getOpposite() == directionToNeighbour
            && neighbourState.isFaceSturdy(level, neighbourPos, state.getValue(FACING))) {
            return state.setValue(ATTACHMENT, BellAttachType.DOUBLE_WALL);
         }
      }

      return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      Direction connectionDir = getConnectedDirection(state).getOpposite();
      return connectionDir == Direction.UP
         ? Block.canSupportCenter(level, pos.above(), Direction.DOWN)
         : FaceAttachedHorizontalDirectionalBlock.canAttach(level, pos, connectionDir);
   }

   private static Direction getConnectedDirection(final BlockState state) {
      return switch ((BellAttachType)state.getValue(ATTACHMENT)) {
         case FLOOR -> Direction.UP;
         case CEILING -> Direction.DOWN;
         default -> state.getValue(FACING).getOpposite();
      };
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(FACING, ATTACHMENT, POWERED);
   }

   @Override
   public BlockState rotate(final BlockState state, final Rotation rotation) {
      return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
   }

   @Override
   public BlockState mirror(final BlockState state, final Mirror mirror) {
      return state.rotate(mirror.getRotation(state.getValue(FACING)));
   }
}
