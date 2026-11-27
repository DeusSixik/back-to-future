// Ported from Minecraft 26.3: net.minecraft.world.level.material.WaterFluid (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.material;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.FluidTags;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.LiquidBlock;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;

public abstract class WaterFluid extends FlowingFluid {
   @Override
   public Fluid getFlowing() {
      return Fluids.FLOWING_WATER;
   }

   @Override
   public Fluid getSource() {
      return Fluids.WATER;
   }

   @Override
   protected void beforeDestroyingBlock(final LevelAccessor level, final BlockPos pos, final BlockState state) {
   }

   @Override
   public int getSlopeFindDistance(final LevelReader level) {
      return 4;
   }

   @Override
   public BlockState createLegacyBlock(final FluidState fluidState) {
      return Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(fluidState));
   }

   @Override
   public boolean isSame(final Fluid other) {
      return other == Fluids.WATER || other == Fluids.FLOWING_WATER;
   }

   @Override
   public int getDropOff(final LevelReader level) {
      return 1;
   }

   @Override
   public int getTickDelay(final LevelReader level) {
      return 5;
   }

   @Override
   public boolean canBeReplacedWith(final FluidState state, final BlockGetter level, final BlockPos pos, final Fluid other, final Direction direction) {
      return direction == Direction.DOWN && !other.is(FluidTags.WATER);
   }

   @Override
   protected float getExplosionResistance() {
      return 100.0F;
   }

   public static class Flowing extends WaterFluid {
      @Override
      protected void createFluidStateDefinition(final StateDefinition.Builder<Fluid, FluidState> builder) {
         super.createFluidStateDefinition(builder);
         builder.add(LEVEL);
      }

      @Override
      public int getAmount(final FluidState fluidState) {
         return fluidState.getValue(LEVEL);
      }

      @Override
      public boolean isSource(final FluidState fluidState) {
         return false;
      }
   }

   public static class Source extends WaterFluid {
      @Override
      public int getAmount(final FluidState fluidState) {
         return 8;
      }

      @Override
      public boolean isSource(final FluidState fluidState) {
         return true;
      }
   }
}
