// Ported from Minecraft 26.3: net.minecraft.world.level.material.LavaFluid (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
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

public abstract class LavaFluid extends FlowingFluid {
   public static final int LIGHT_EMISSION = 15;
   public static final float MIN_LEVEL_CUTOFF = 0.44444445F;

   @Override
   public Fluid getFlowing() {
      return Fluids.FLOWING_LAVA;
   }

   @Override
   public Fluid getSource() {
      return Fluids.LAVA;
   }

   private boolean hasFlammableNeighbours(final LevelReader level, final BlockPos pos) {
      for (Direction direction : Direction.values()) {
         if (this.isFlammable(level, pos.relative(direction))) {
            return true;
         }
      }

      return false;
   }

   private boolean isFlammable(final LevelReader level, final BlockPos pos) {
      return level.isInsideBuildHeight(pos.getY()) && !level.hasChunkAt(pos) ? false : level.getBlockState(pos).ignitedByLava();
   }

   @Override
   protected void beforeDestroyingBlock(final LevelAccessor level, final BlockPos pos, final BlockState state) {
      this.fizz(level, pos);
   }

   @Override
   public int getSlopeFindDistance(final LevelReader level) {
      return isFastLava(level) ? 4 : 2;
   }

   @Override
   public BlockState createLegacyBlock(final FluidState fluidState) {
      return Blocks.LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(fluidState));
   }

   @Override
   public boolean isSame(final Fluid other) {
      return other == Fluids.LAVA || other == Fluids.FLOWING_LAVA;
   }

   @Override
   public int getDropOff(final LevelReader level) {
      return isFastLava(level) ? 1 : 2;
   }

   @Override
   public boolean canBeReplacedWith(final FluidState state, final BlockGetter level, final BlockPos pos, final Fluid other, final Direction direction) {
      return state.getHeight(level, pos) >= 0.44444445F && other.is(FluidTags.WATER);
   }

   @Override
   public int getTickDelay(final LevelReader level) {
      return isFastLava(level) ? 10 : 30;
   }

   private void fizz(final LevelAccessor level, final BlockPos pos) {
      level.levelEvent(1501, pos, 0);
   }

   @Override
   protected void spreadTo(final LevelAccessor level, final BlockPos pos, final BlockState state, final Direction direction, final FluidState target) {
      if (direction == Direction.DOWN) {
         FluidState fluidState = level.getFluidState(pos);
         if (this.is(FluidTags.LAVA) && fluidState.is(FluidTags.WATER)) {
            if (state.getBlock() instanceof LiquidBlock) {
               level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
            }

            this.fizz(level, pos);
            return;
         }
      }

      super.spreadTo(level, pos, state, direction, target);
   }

   @Override
   protected boolean isRandomlyTicking() {
      return true;
   }

   @Override
   protected float getExplosionResistance() {
      return 100.0F;
   }

   private static boolean isFastLava(final LevelReader level) {
      return false; // futureold: the dimension's fast lava is the game's
   }

   public static class Flowing extends LavaFluid {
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

   public static class Source extends LavaFluid {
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
