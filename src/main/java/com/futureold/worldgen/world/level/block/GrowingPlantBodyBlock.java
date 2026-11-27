// Ported from Minecraft 26.3: net.minecraft.world.level.block.GrowingPlantBodyBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.BlockUtil;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public abstract class GrowingPlantBodyBlock extends GrowingPlantBlock implements BonemealableBlock {
   protected GrowingPlantBodyBlock(
      final BlockBehaviour.Properties properties, final Direction growthDirection, final VoxelShape shape, final boolean scheduleFluidTicks
   ) {
      super(properties, growthDirection, shape, scheduleFluidTicks);
   }

   protected BlockState updateHeadAfterConvertedFromBody(final BlockState bodyState, final BlockState headState) {
      return headState;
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
      if (directionToNeighbour == this.growthDirection.getOpposite() && !state.canSurvive(level, pos)) {
         ticks.scheduleTick(pos, this, 1);
      }

      GrowingPlantHeadBlock headBlock = this.getHeadBlock();
      if (directionToNeighbour == this.growthDirection && !neighbourState.is(this) && !neighbourState.is(headBlock)) {
         return this.updateHeadAfterConvertedFromBody(state, headBlock.getStateForPlacement(random));
      }

      if (this.scheduleFluidTicks) {
         ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      Optional<BlockPos> headPos = this.getHeadPos(level, pos, state.getBlock());
      if (headPos.isEmpty()) {
         return false;
      }

      BlockPos growthPos = headPos.get().relative(this.growthDirection);
      return this.getHeadBlock().canGrowInto(level.getBlockState(growthPos)) && level.isInsideBuildHeight(growthPos);
   }

   private Optional<BlockPos> getHeadPos(final BlockGetter level, final BlockPos pos, final Block bodyBlock) {
      return BlockUtil.getTopConnectedBlock(level, pos, bodyBlock, this.growthDirection, this.getHeadBlock());
   }

   @Override
   protected Block getBodyBlock() {
      return this;
   }
}
