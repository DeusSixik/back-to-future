// Ported from Minecraft 26.3: net.minecraft.world.level.block.MossyCarpetBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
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
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import com.futureold.worldgen.world.level.block.state.properties.WallSide;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;
import com.futureold.worldgen.annotations.Nullable;

public class MossyCarpetBlock extends Block implements BonemealableBlock {
   public static final BooleanProperty BASE = BlockStateProperties.BOTTOM;
   public static final EnumProperty<WallSide> NORTH = BlockStateProperties.NORTH_WALL;
   public static final EnumProperty<WallSide> EAST = BlockStateProperties.EAST_WALL;
   public static final EnumProperty<WallSide> SOUTH = BlockStateProperties.SOUTH_WALL;
   public static final EnumProperty<WallSide> WEST = BlockStateProperties.WEST_WALL;
   public static final Map<Direction, EnumProperty<WallSide>> PROPERTY_BY_DIRECTION = ImmutableMap.copyOf(
      Maps.newEnumMap(Map.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST))
   );
   private final Function<BlockState, VoxelShape> shapes;

   public MossyCarpetBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(BASE, true)
            .setValue(NORTH, WallSide.NONE)
            .setValue(EAST, WallSide.NONE)
            .setValue(SOUTH, WallSide.NONE)
            .setValue(WEST, WallSide.NONE)
      );
      this.shapes = this.makeShapes();
   }

   public Function<BlockState, VoxelShape> makeShapes() {
      Map<Direction, VoxelShape> low = Shapes.rotateHorizontal(Block.boxZ(16.0, 0.0, 10.0, 0.0, 1.0));
      Map<Direction, VoxelShape> tall = Shapes.rotateAll(Block.boxZ(16.0, 0.0, 1.0));
      return this.getShapeForEachState(state -> {
         VoxelShape shape = state.getValue(BASE) ? tall.get(Direction.DOWN) : Shapes.empty();

         for (Entry<Direction, EnumProperty<WallSide>> entry : PROPERTY_BY_DIRECTION.entrySet()) {
            switch ((WallSide)state.getValue(entry.getValue())) {
               case NONE:
               default:
                  break;
               case LOW:
                  shape = Shapes.or(shape, low.get(entry.getKey()));
                  break;
               case TALL:
                  shape = Shapes.or(shape, tall.get(entry.getKey()));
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
   protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return state.getValue(BASE) ? this.shapes.apply(this.defaultBlockState()) : Shapes.empty();
   }

   @Override
   protected boolean propagatesSkylightDown(final BlockState state) {
      return true;
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockState belowState = level.getBlockState(pos.below());
      return state.getValue(BASE) ? !belowState.isAir() : belowState.is(this) && belowState.getValue(BASE);
   }

   private static boolean hasFaces(final BlockState blockState) {
      if (blockState.getValue(BASE)) {
         return true;
      }

      for (EnumProperty<WallSide> property : PROPERTY_BY_DIRECTION.values()) {
         if (blockState.getValue(property) != WallSide.NONE) {
            return true;
         }
      }

      return false;
   }

   private static boolean canSupportAtFace(final BlockGetter level, final BlockPos pos, final Direction direction) {
      return direction == Direction.UP ? false : MultifaceBlock.canAttachTo(level, pos, direction);
   }

   private static BlockState getUpdatedState(BlockState state, final BlockGetter level, final BlockPos pos, boolean createSides) {
      BlockState aboveState = null;
      BlockState belowState = null;
      createSides |= state.getValue(BASE);

      for (Direction direction : Direction.Plane.HORIZONTAL) {
         EnumProperty<WallSide> property = getPropertyForFace(direction);
         WallSide side = canSupportAtFace(level, pos, direction) ? (createSides ? WallSide.LOW : state.getValue(property)) : WallSide.NONE;
         if (side == WallSide.LOW) {
            if (aboveState == null) {
               aboveState = level.getBlockState(pos.above());
            }

            if (aboveState.is(Blocks.PALE_MOSS_CARPET) && aboveState.getValue(property) != WallSide.NONE && !aboveState.getValue(BASE)) {
               side = WallSide.TALL;
            }

            if (!state.getValue(BASE)) {
               if (belowState == null) {
                  belowState = level.getBlockState(pos.below());
               }

               if (belowState.is(Blocks.PALE_MOSS_CARPET) && belowState.getValue(property) == WallSide.NONE) {
                  side = WallSide.NONE;
               }
            }
         }

         state = state.setValue(property, side);
      }

      return state;
   }

   public static void placeAt(final LevelAccessor level, final BlockPos pos, final RandomSource random, final @Block.UpdateFlags int updateType) {
      BlockState simpleCarpetLayer = Blocks.PALE_MOSS_CARPET.defaultBlockState();
      BlockState adjustedCarpetLayer = getUpdatedState(simpleCarpetLayer, level, pos, true);
      level.setBlock(pos, adjustedCarpetLayer, updateType);
      BlockState state = createTopperWithSideChance(level, pos, random::nextBoolean);
      if (!state.isAir()) {
         level.setBlock(pos.above(), state, updateType);
         BlockState updateBottomCarpet = getUpdatedState(adjustedCarpetLayer, level, pos, true);
         level.setBlock(pos, updateBottomCarpet, updateType);
      }
   }

   private static BlockState createTopperWithSideChance(final BlockGetter level, final BlockPos pos, final BooleanSupplier sideSurvivalTest) {
      BlockPos above = pos.above();
      BlockState abovePreviousState = level.getBlockState(above);
      boolean isMossyCarpetAbove = abovePreviousState.is(Blocks.PALE_MOSS_CARPET);
      if ((!isMossyCarpetAbove || !abovePreviousState.getValue(BASE)) && (isMossyCarpetAbove || abovePreviousState.canBeReplaced())) {
         BlockState noCarpetBaseState = Blocks.PALE_MOSS_CARPET.defaultBlockState().setValue(BASE, false);
         BlockState aboveState = getUpdatedState(noCarpetBaseState, level, pos.above(), true);

         for (Direction direction : Direction.Plane.HORIZONTAL) {
            EnumProperty<WallSide> property = getPropertyForFace(direction);
            if (aboveState.getValue(property) != WallSide.NONE && !sideSurvivalTest.getAsBoolean()) {
               aboveState = aboveState.setValue(property, WallSide.NONE);
            }
         }

         return hasFaces(aboveState) && aboveState != abovePreviousState ? aboveState : Blocks.AIR.defaultBlockState();
      } else {
         return Blocks.AIR.defaultBlockState();
      }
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
         return Blocks.AIR.defaultBlockState();
      }

      BlockState blockState = getUpdatedState(state, level, pos, false);
      return !hasFaces(blockState) ? Blocks.AIR.defaultBlockState() : blockState;
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(BASE, NORTH, EAST, SOUTH, WEST);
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
      return switch (mirror) {
         case LEFT_RIGHT -> (BlockState)state.setValue(NORTH, state.getValue(SOUTH)).setValue(SOUTH, state.getValue(NORTH));
         case FRONT_BACK -> (BlockState)state.setValue(EAST, state.getValue(WEST)).setValue(WEST, state.getValue(EAST));
         default -> super.mirror(state, mirror);
      };
   }

   public static @Nullable EnumProperty<WallSide> getPropertyForFace(final Direction direction) {
      return PROPERTY_BY_DIRECTION.get(direction);
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      return state.getValue(BASE) && !createTopperWithSideChance(level, pos, () -> true).isAir();
   }
}
