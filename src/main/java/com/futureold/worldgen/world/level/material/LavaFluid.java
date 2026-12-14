// Ported from Minecraft 26.4: net.minecraft.world.level.material.LavaFluid (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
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

public class LavaFluid extends FlowingFluid {
   public static final int LIGHT_EMISSION = 15;
   public static final float MIN_LEVEL_CUTOFF = 0.44444445F;
   private static final double FAST_FLOW_SCALE = 0.007;
   private static final double SLOW_FLOW_SCALE = 0.0023333333333333335;

   public LavaFluid(final Fluid.Properties properties) {
      super(properties);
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
   public int getDropOff(final LevelReader level) {
      return isFastLava(level) ? 1 : 2;
   }

   @Override
   public boolean canBeReplacedWith(final FluidState state, final BlockGetter level, final BlockPos pos, final FluidState other, final Direction direction) {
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
         if (fluidState.is(FluidTags.WATER)) {
            if (state.getBlock() instanceof LiquidBlock) {
               level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
            }

            this.fizz(level, pos);
            return;
         }
      }

      super.spreadTo(level, pos, state, direction, target);
   }

   private static boolean isFastLava(final LevelReader level) {
      return false; // futureold: the dimension's fast lava is the game's
   }
}
