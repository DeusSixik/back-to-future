// Ported from Minecraft 26.3: net.minecraft.world.level.block.ChestBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.Map;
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
import com.futureold.worldgen.world.level.block.state.properties.ChestType;
import com.futureold.worldgen.world.level.block.state.properties.EnumProperty;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class ChestBlock extends AbstractChestBlock implements SimpleWaterloggedBlock {
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final EnumProperty<ChestType> TYPE = BlockStateProperties.CHEST_TYPE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final int EVENT_SET_OPEN_COUNT = 1;
   private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 14.0);
   private static final Map<Direction, VoxelShape> HALF_SHAPES = Shapes.rotateHorizontal(Block.boxZ(14.0, 0.0, 14.0, 0.0, 15.0));

   protected ChestBlock(final BlockBehaviour.Properties properties) {
      super(properties);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TYPE, ChestType.SINGLE).setValue(WATERLOGGED, false));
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

      if (this.chestCanConnectTo(neighbourState) && directionToNeighbour.getAxis().isHorizontal()) {
         ChestType neighbourType = neighbourState.getValue(TYPE);
         if (state.getValue(TYPE) == ChestType.SINGLE
            && neighbourType != ChestType.SINGLE
            && state.getValue(FACING) == neighbourState.getValue(FACING)
            && getConnectedDirection(neighbourState) == directionToNeighbour.getOpposite()) {
            return state.setValue(TYPE, neighbourType.getOpposite());
         }
      } else if (getConnectedDirection(state) == directionToNeighbour) {
         return state.setValue(TYPE, ChestType.SINGLE);
      }

      return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   public boolean chestCanConnectTo(final BlockState blockState) {
      return blockState.is(this);
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return switch ((ChestType)state.getValue(TYPE)) {
         case SINGLE -> SHAPE;
         case LEFT, RIGHT -> (VoxelShape)HALF_SHAPES.get(getConnectedDirection(state));
      };
   }

   public static Direction getConnectedDirection(final BlockState state) {
      Direction facing = state.getValue(FACING);
      return state.getValue(TYPE) == ChestType.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
   }

   public static BlockPos getConnectedBlockPos(final BlockPos pos, final BlockState state) {
      Direction connectedDirection = getConnectedDirection(state);
      return pos.relative(connectedDirection);
   }

   @Override
   protected FluidState getFluidState(final BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public static boolean isChestBlockedAt(final LevelAccessor level, final BlockPos pos) {
      return isBlockedChestByBlock(level, pos) || isCatSittingOnChest(level, pos);
   }

   private static boolean isBlockedChestByBlock(final BlockGetter level, final BlockPos pos) {
      BlockPos above = pos.above();
      return level.getBlockState(above).isRedstoneConductor(level, above);
   }

   private static boolean isCatSittingOnChest(final LevelAccessor level, final BlockPos pos) {

      return false;
   }

   @Override
   protected boolean hasAnalogOutputSignal(final BlockState state) {
      return true;
   }

   @Override
   protected BlockState rotate(final BlockState state, final Rotation rotation) {
      return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
   }

   @Override
   protected BlockState mirror(final BlockState state, final Mirror mirror) {
      return state.rotate(mirror.getRotation(state.getValue(FACING)));
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(FACING, TYPE, WATERLOGGED);
   }
}
