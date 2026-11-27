// Ported from Minecraft 26.3: net.minecraft.world.level.block.PointedDripstoneBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.Fluid;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.world.phys.shapes.BooleanOp;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class PointedDripstoneBlock extends SpeleothemBlock {
   private static final int MAX_SEARCH_LENGTH_WHEN_CHECKING_DRIP_TYPE = 11;
   private static final float DRIP_PROBABILITY_PER_ANIMATE_TICK = 0.02F;
   private static final float DRIP_PROBABILITY_PER_ANIMATE_TICK_IF_UNDER_LIQUID_SOURCE = 0.12F;
   private static final int MAX_SEARCH_LENGTH_BETWEEN_STALACTITE_TIP_AND_CAULDRON = 11;
   private static final float WATER_TRANSFER_PROBABILITY_PER_RANDOM_TICK = 0.17578125F;
   private static final float LAVA_TRANSFER_PROBABILITY_PER_RANDOM_TICK = 0.05859375F;
   private static final float STALAGMITE_FALL_DISTANCE_OFFSET = 2.5F;
   private static final int STALAGMITE_FALL_DAMAGE_MODIFIER = 2;
   private static final double STALACTITE_DRIP_START_PIXEL = SHAPE_TIP_DOWN.min(Direction.Axis.Y);
   private static final VoxelShape REQUIRED_SPACE_TO_DRIP_THROUGH_NON_SOLID_BLOCK = Block.column(4.0, 0.0, 16.0);

   public PointedDripstoneBlock(final BlockState blockToGrowOn, final BlockBehaviour.Properties properties) {
      super(blockToGrowOn, properties);
   }

   @Override
   protected @LevelEvent.Value int getStalactiteLandingSound() {
      return 1045;
   }

   private static boolean canFillCauldron(final Fluid fluidAbove) {
      return fluidAbove == Fluids.LAVA || fluidAbove == Fluids.WATER;
   }

   @Override
   protected boolean canGrow(final LevelReader level, final BlockPos pos) {
      FluidState fluidState = level.getBlockState(pos.above(2)).getFluidState();
      return super.canGrow(level, pos) && fluidState.is(Fluids.WATER) && fluidState.isSource();
   }

   @Override
   protected boolean blocksStalagmiteScan(final LevelReader level, final BlockPos pos, final BlockState state) {
      return !canDripThrough(level, pos, state);
   }

   private static boolean canDripThrough(final BlockGetter level, final BlockPos pos, final BlockState state) {
      if (state.isAir()) {
         return true;
      }

      if (state.isSolidRender()) {
         return false;
      }

      if (!state.getFluidState().isEmpty()) {
         return false;
      }

      VoxelShape collisionShape = state.getCollisionShape(level, pos);
      return !Shapes.joinIsNotEmpty(REQUIRED_SPACE_TO_DRIP_THROUGH_NON_SOLID_BLOCK, collisionShape, BooleanOp.AND);
   }

   private record FluidInfo(BlockPos pos, Fluid fluid, BlockState sourceState) {
   }
}
