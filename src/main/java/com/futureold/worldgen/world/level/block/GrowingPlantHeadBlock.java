// Ported from Minecraft 26.4: net.minecraft.world.level.block.GrowingPlantHeadBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public abstract class GrowingPlantHeadBlock extends GrowingPlantBlock implements BonemealableBlock {
   public static final IntegerProperty AGE = BlockStateProperties.AGE_25;
   public static final int MAX_AGE = 25;
   private final double growPerTickProbability;

   protected GrowingPlantHeadBlock(
      final BlockBehaviour.Properties properties,
      final Direction growthDirection,
      final VoxelShape shape,
      final boolean scheduleFluidTicks,
      final double growPerTickProbability
   ) {
      super(properties, growthDirection, shape, scheduleFluidTicks);
      this.growPerTickProbability = growPerTickProbability;
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }

   @Override
   public BlockState getStateForPlacement(final RandomSource random) {
      return this.defaultBlockState().setValue(AGE, random.nextInt(25));
   }

   @Override
   protected boolean isRandomlyTicking(final BlockState state) {
      return state.getValue(AGE) < 25;
   }

   protected BlockState getGrowIntoState(final BlockState growFromState, final RandomSource random) {
      return growFromState.cycle(AGE);
   }

   public BlockState getMaxAgeState(final BlockState fromState) {
      return fromState.setValue(AGE, 25);
   }

   public boolean isMaxAge(final BlockState state) {
      return state.getValue(AGE) == 25;
   }

   protected BlockState updateBodyAfterConvertedFromHead(final BlockState headState, final BlockState bodyState) {
      return bodyState;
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
      if (directionToNeighbour == this.growthDirection.getOpposite()) {
         if (!state.canSurvive(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
         } else {
            BlockState neighborInGrowthDirection = level.getBlockState(pos.relative(this.growthDirection));
            if (neighborInGrowthDirection.is(this) || neighborInGrowthDirection.is(this.getBodyBlock())) {
               return this.updateBodyAfterConvertedFromHead(state, this.getBodyBlock().defaultBlockState());
            }
         }
      }

      if (directionToNeighbour != this.growthDirection || !neighbourState.is(this) && !neighbourState.is(this.getBodyBlock())) {
         if (this.scheduleFluidTicks) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
         }

         return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
      } else {
         return this.updateBodyAfterConvertedFromHead(state, this.getBodyBlock().defaultBlockState());
      }
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(AGE);
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      BlockPos growthPos = pos.relative(this.growthDirection);
      return this.canGrowInto(level.getBlockState(growthPos)) && level.isInsideBuildHeight(growthPos);
   }

   protected abstract int getBlocksToGrowWhenBonemealed(final RandomSource random);

   protected abstract boolean canGrowInto(final BlockState state);

   @Override
   protected GrowingPlantHeadBlock getHeadBlock() {
      return this;
   }
}
