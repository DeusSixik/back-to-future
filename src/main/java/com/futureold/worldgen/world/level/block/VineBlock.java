// Ported from Minecraft 26.3: net.minecraft.world.level.block.VineBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class VineBlock extends Block {
   private static final int SEARCH_RADIUS = 4;
   private static final int MAX_NEIGHBORS_TO_GROW = 4;
   public static final BooleanProperty UP = PipeBlock.UP;
   public static final BooleanProperty NORTH = PipeBlock.NORTH;
   public static final BooleanProperty EAST = PipeBlock.EAST;
   public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
   public static final BooleanProperty WEST = PipeBlock.WEST;
   public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION
      .entrySet()
      .stream()
      .filter(e -> e.getKey() != Direction.DOWN)
      .collect(Util.toMap());
   private final Function<BlockState, VoxelShape> shapes;

   public VineBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(
         this.stateDefinition.any().setValue(UP, false).setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false)
      );
      this.shapes = this.makeShapes();
   }

   private Function<BlockState, VoxelShape> makeShapes() {
      Map<Direction, VoxelShape> shapes = Shapes.rotateAll(Block.boxZ(16.0, 0.0, 1.0));
      return this.getShapeForEachState(state -> {
         VoxelShape shape = Shapes.empty();

         for (Entry<Direction, BooleanProperty> entry : PROPERTY_BY_DIRECTION.entrySet()) {
            if (state.getValue(entry.getValue())) {
               shape = Shapes.or(shape, shapes.get(entry.getKey()));
            }
         }

         return shape.isEmpty() ? Shapes.block() : shape;
      });
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return this.shapes.apply(state);
   }

   @Override
   protected boolean propagatesSkylightDown(final BlockState state) {
      return true;
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      return this.hasFaces(this.getUpdatedState(state, level, pos));
   }

   private boolean hasFaces(final BlockState blockState) {
      return this.countFaces(blockState) > 0;
   }

   private int countFaces(final BlockState blockState) {
      int count = 0;

      for (BooleanProperty property : PROPERTY_BY_DIRECTION.values()) {
         if (blockState.getValue(property)) {
            count++;
         }
      }

      return count;
   }

   private boolean canSupportAtFace(final BlockGetter level, final BlockPos pos, final Direction direction) {
      if (direction == Direction.DOWN) {
         return false;
      }

      BlockPos relative = pos.relative(direction);
      if (isAcceptableNeighbour(level, relative, direction)) {
         return true;
      }

      if (direction.getAxis() == Direction.Axis.Y) {
         return false;
      }

      BooleanProperty property = PROPERTY_BY_DIRECTION.get(direction);
      BlockState aboveState = level.getBlockState(pos.above());
      return aboveState.is(this) && aboveState.getValue(property);
   }

   public static boolean isAcceptableNeighbour(final BlockGetter level, final BlockPos neighbourPos, final Direction directionToNeighbour) {
      return MultifaceBlock.canAttachTo(level, directionToNeighbour, neighbourPos, level.getBlockState(neighbourPos));
   }

   private BlockState getUpdatedState(BlockState state, final BlockGetter level, final BlockPos pos) {
      BlockPos abovePos = pos.above();
      if (state.getValue(UP)) {
         state = state.setValue(UP, isAcceptableNeighbour(level, abovePos, Direction.DOWN));
      }

      BlockState aboveState = null;

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         BooleanProperty property = getPropertyForFace(direction);
         if (state.getValue(property)) {
            boolean canSupport = this.canSupportAtFace(level, pos, direction);
            if (!canSupport) {
               if (aboveState == null) {
                  aboveState = level.getBlockState(abovePos);
               }

               canSupport = aboveState.is(this) && aboveState.getValue(property);
            }

            state = state.setValue(property, canSupport);
         }
      }

      return state;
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
      if (directionToNeighbour == Direction.DOWN) {
         return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
      }

      BlockState blockState = this.getUpdatedState(state, level, pos);
      return !this.hasFaces(blockState) ? Blocks.AIR.defaultBlockState() : blockState;
   }

   private BlockState copyRandomFaces(final BlockState from, BlockState to, final RandomSource random) {
      for (Direction direction : Direction.Plane.HORIZONTAL) {
         if (random.nextBoolean()) {
            BooleanProperty propertyForFace = getPropertyForFace(direction);
            if (from.getValue(propertyForFace)) {
               to = to.setValue(propertyForFace, true);
            }
         }
      }

      return to;
   }

   private boolean hasHorizontalConnection(final BlockState state) {
      return state.getValue(NORTH) || state.getValue(EAST) || state.getValue(SOUTH) || state.getValue(WEST);
   }

   private boolean canSpread(final LevelReader level, final BlockPos pos) {
      BlockPos minPos = pos.offset(-4, -1, -4);
      BlockPos maxPos = pos.offset(4, 1, 4);
      return level.findBlocksIn(minPos, maxPos).filterState(state -> state.is(this)).atMostMatched(4);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(UP, NORTH, EAST, SOUTH, WEST);
   }

   @Override
   protected BlockState rotate(final BlockState state, final Rotation rotation) {
      return switch (rotation) {
         case CLOCKWISE_180 -> (BlockState)state.setValue(NORTH, state.getValue(SOUTH))
            .setValue(EAST, state.getValue(WEST))
            .setValue(SOUTH, state.getValue(NORTH))
            .setValue(WEST, state.getValue(EAST));
         case COUNTERCLOCKWISE_90 -> (BlockState)state.setValue(NORTH, state.getValue(EAST))
            .setValue(EAST, state.getValue(SOUTH))
            .setValue(SOUTH, state.getValue(WEST))
            .setValue(WEST, state.getValue(NORTH));
         case CLOCKWISE_90 -> (BlockState)state.setValue(NORTH, state.getValue(WEST))
            .setValue(EAST, state.getValue(NORTH))
            .setValue(SOUTH, state.getValue(EAST))
            .setValue(WEST, state.getValue(SOUTH));
         default -> state;
      };
   }

   @Override
   protected BlockState mirror(final BlockState state, final Mirror mirror) {
      switch (mirror) {
         case LEFT_RIGHT:
            return state.setValue(NORTH, state.getValue(SOUTH)).setValue(SOUTH, state.getValue(NORTH));
         case FRONT_BACK:
            return state.setValue(EAST, state.getValue(WEST)).setValue(WEST, state.getValue(EAST));
         default:
            return super.mirror(state, mirror);
      }
   }

   public static BooleanProperty getPropertyForFace(final Direction direction) {
      return PROPERTY_BY_DIRECTION.get(direction);
   }
}
