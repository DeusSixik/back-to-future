// Ported from Minecraft 26.3: net.minecraft.world.level.block.RedstoneWireBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.ARGB;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.level.block.state.properties.RedstoneSide;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;
import com.futureold.worldgen.annotations.Nullable;

public class RedstoneWireBlock extends Block {
   public static final EnumProperty<RedstoneSide> NORTH = BlockStateProperties.NORTH_REDSTONE;
   public static final EnumProperty<RedstoneSide> EAST = BlockStateProperties.EAST_REDSTONE;
   public static final EnumProperty<RedstoneSide> SOUTH = BlockStateProperties.SOUTH_REDSTONE;
   public static final EnumProperty<RedstoneSide> WEST = BlockStateProperties.WEST_REDSTONE;
   public static final IntegerProperty POWER = BlockStateProperties.POWER;
   public static final Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION = ImmutableMap.copyOf(
      Maps.newEnumMap(Map.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST))
   );
   private static final int[] COLORS = Util.make(new int[16], list -> {
      for (int i = 0; i <= 15; i++) {
         float power = i / 15.0F;
         float red = power * 0.6F + (power > 0.0F ? 0.4F : 0.3F);
         float green = Mth.clamp(power * power * 0.7F - 0.5F, 0.0F, 1.0F);
         float blue = Mth.clamp(power * power * 0.6F - 0.7F, 0.0F, 1.0F);
         list[i] = ARGB.colorFromFloat(1.0F, red, green, blue);
      }
   });
   private static final float PARTICLE_DENSITY = 0.2F;
   private final Function<BlockState, VoxelShape> shapes;
   private final BlockState crossState;
   private boolean shouldSignal = true;

   public RedstoneWireBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(NORTH, RedstoneSide.NONE)
            .setValue(EAST, RedstoneSide.NONE)
            .setValue(SOUTH, RedstoneSide.NONE)
            .setValue(WEST, RedstoneSide.NONE)
            .setValue(POWER, 0)
      );
      this.shapes = this.makeShapes();
      this.crossState = this.defaultBlockState()
         .setValue(NORTH, RedstoneSide.SIDE)
         .setValue(EAST, RedstoneSide.SIDE)
         .setValue(SOUTH, RedstoneSide.SIDE)
         .setValue(WEST, RedstoneSide.SIDE);
   }

   private Function<BlockState, VoxelShape> makeShapes() {
      int height = 1;
      int width = 10;
      VoxelShape dot = Block.column(10.0, 0.0, 1.0);
      Map<Direction, VoxelShape> floor = Shapes.rotateHorizontal(Block.boxZ(10.0, 0.0, 1.0, 0.0, 8.0));
      Map<Direction, VoxelShape> up = Shapes.rotateHorizontal(Block.boxZ(10.0, 16.0, 0.0, 1.0));
      return this.getShapeForEachState(state -> {
         VoxelShape shape = dot;

         for (Entry<Direction, EnumProperty<RedstoneSide>> entry : PROPERTY_BY_DIRECTION.entrySet()) {
            shape = switch ((RedstoneSide)state.getValue(entry.getValue())) {
               case UP -> Shapes.or(shape, floor.get(entry.getKey()), up.get(entry.getKey()));
               case SIDE -> Shapes.or(shape, floor.get(entry.getKey()));
               case NONE -> shape;
            };
         }

         return shape;
      }, POWER);
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return this.shapes.apply(state);
   }

   private BlockState getConnectionState(final BlockGetter level, BlockState state, final BlockPos pos) {
      boolean wasDot = isDot(state);
      state = this.getMissingConnections(level, this.defaultBlockState().setValue(POWER, state.getValue(POWER)), pos);
      if (wasDot && isDot(state)) {
         return state;
      }

      boolean north = state.getValue(NORTH).isConnected();
      boolean south = state.getValue(SOUTH).isConnected();
      boolean east = state.getValue(EAST).isConnected();
      boolean west = state.getValue(WEST).isConnected();
      boolean northSouthEmpty = !north && !south;
      boolean eastWestEmpty = !east && !west;
      if (!west && northSouthEmpty) {
         state = state.setValue(WEST, RedstoneSide.SIDE);
      }

      if (!east && northSouthEmpty) {
         state = state.setValue(EAST, RedstoneSide.SIDE);
      }

      if (!north && eastWestEmpty) {
         state = state.setValue(NORTH, RedstoneSide.SIDE);
      }

      if (!south && eastWestEmpty) {
         state = state.setValue(SOUTH, RedstoneSide.SIDE);
      }

      return state;
   }

   private BlockState getMissingConnections(final BlockGetter level, BlockState state, final BlockPos pos) {
      boolean canConnectUp = !level.getBlockState(pos.above()).isRedstoneConductor(level, pos);

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         if (!state.getValue(PROPERTY_BY_DIRECTION.get(direction)).isConnected()) {
            RedstoneSide sideConnection = this.getConnectingSide(level, pos, direction, canConnectUp);
            state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), sideConnection);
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
         return !this.canSurviveOn(level, neighbourPos, neighbourState) ? Blocks.AIR.defaultBlockState() : state;
      }

      if (directionToNeighbour == Direction.UP) {
         return this.getConnectionState(level, state, pos);
      }

      RedstoneSide sideConnection = this.getConnectingSide(level, pos, directionToNeighbour);
      return sideConnection.isConnected() == state.getValue(PROPERTY_BY_DIRECTION.get(directionToNeighbour)).isConnected() && !isCross(state)
         ? state.setValue(PROPERTY_BY_DIRECTION.get(directionToNeighbour), sideConnection)
         : this.getConnectionState(
            level, this.crossState.setValue(POWER, state.getValue(POWER)).setValue(PROPERTY_BY_DIRECTION.get(directionToNeighbour), sideConnection), pos
         );
   }

   private static boolean isCross(final BlockState state) {
      return state.getValue(NORTH).isConnected()
         && state.getValue(SOUTH).isConnected()
         && state.getValue(EAST).isConnected()
         && state.getValue(WEST).isConnected();
   }

   private static boolean isDot(final BlockState state) {
      return !state.getValue(NORTH).isConnected()
         && !state.getValue(SOUTH).isConnected()
         && !state.getValue(EAST).isConnected()
         && !state.getValue(WEST).isConnected();
   }

   @Override
   protected void updateIndirectNeighbourShapes(
      final BlockState state, final LevelAccessor level, final BlockPos pos, final @Block.UpdateFlags int updateFlags, final int updateLimit
   ) {
      BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         RedstoneSide value = state.getValue(PROPERTY_BY_DIRECTION.get(direction));
         if (value != RedstoneSide.NONE && !level.getBlockState(blockPos.setWithOffset(pos, direction)).is(this)) {
            blockPos.move(Direction.DOWN);
            BlockState blockStateDown = level.getBlockState(blockPos);
            if (blockStateDown.is(this)) {
               BlockPos neighborPos = blockPos.relative(direction.getOpposite());
               level.neighborShapeChanged(direction.getOpposite(), blockPos, neighborPos, level.getBlockState(neighborPos), updateFlags, updateLimit);
            }

            blockPos.setWithOffset(pos, direction).move(Direction.UP);
            BlockState blockStateUp = level.getBlockState(blockPos);
            if (blockStateUp.is(this)) {
               BlockPos neighborPos = blockPos.relative(direction.getOpposite());
               level.neighborShapeChanged(direction.getOpposite(), blockPos, neighborPos, level.getBlockState(neighborPos), updateFlags, updateLimit);
            }
         }
      }
   }

   private RedstoneSide getConnectingSide(final BlockGetter level, final BlockPos pos, final Direction direction) {
      return this.getConnectingSide(level, pos, direction, !level.getBlockState(pos.above()).isRedstoneConductor(level, pos));
   }

   private RedstoneSide getConnectingSide(final BlockGetter level, final BlockPos pos, final Direction direction, final boolean canConnectUp) {
      BlockPos relativePos = pos.relative(direction);
      BlockState relativeState = level.getBlockState(relativePos);
      if (canConnectUp) {
         boolean isPlaceableAbove = relativeState.getBlock() instanceof TrapDoorBlock || this.canSurviveOn(level, relativePos, relativeState);
         if (isPlaceableAbove && shouldConnectTo(level, relativePos.above())) {
            if (relativeState.isFaceSturdy(level, relativePos, direction.getOpposite())) {
               return RedstoneSide.UP;
            }

            return RedstoneSide.SIDE;
         }
      }

      return !shouldConnectTo(relativeState, level, relativePos, direction)
            && (relativeState.isRedstoneConductor(level, relativePos) || !shouldConnectTo(level, relativePos.below()))
         ? RedstoneSide.NONE
         : RedstoneSide.SIDE;
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockPos below = pos.below();
      BlockState belowState = level.getBlockState(below);
      return this.canSurviveOn(level, below, belowState);
   }

   private boolean canSurviveOn(final BlockGetter level, final BlockPos relativePos, final BlockState relativeState) {
      return relativeState.isFaceSturdy(level, relativePos, Direction.UP) || relativeState.is(Blocks.HOPPER);
   }

   @Override
   protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
      return !this.shouldSignal ? 0 : state.getSignal(level, pos, direction);
   }

   @Override
   protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
      if (this.shouldSignal && direction != Direction.DOWN) {
         int power = this.ownSignal(state, level, pos);
         if (power == 0) {
            return 0;
         } else {
            return direction != Direction.UP
                  && !this.getConnectionState(level, state, pos).getValue(PROPERTY_BY_DIRECTION.get(direction.getOpposite())).isConnected()
               ? 0
               : power;
         }
      } else {
         return 0;
      }
   }

   @Override
   protected int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
      return state.getValue(POWER);
   }

   @Override
   protected boolean shouldRedstoneWireConnectTo(final BlockState state, final BlockGetter level, final BlockPos pos, final @Nullable Direction direction) {
      return true;
   }

   protected static boolean shouldConnectTo(final BlockGetter level, final BlockPos pos) {
      return shouldConnectTo(level.getBlockState(pos), level, pos, null);
   }

   protected static boolean shouldConnectTo(final BlockState state, final BlockGetter level, final BlockPos pos, final @Nullable Direction direction) {
      return state.shouldRedstoneWireConnectTo(level, pos, direction);
   }

   @Override
   protected boolean isSignalSource(final BlockState state) {
      return this.shouldSignal;
   }

   public static int getColorForPower(final int power) {
      return COLORS[power];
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

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(NORTH, EAST, SOUTH, WEST, POWER);
   }
}
