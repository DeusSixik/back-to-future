// Ported from Minecraft 26.4: net.minecraft.world.level.material.WaterFluid (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.material;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.FluidTags;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.LiquidBlock;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class WaterFluid extends FlowingFluid {
   public static final double FLOW_SCALE = 0.014;

   public WaterFluid(final Fluid.Properties properties) {
      super(properties);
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
   public int getDropOff(final LevelReader level) {
      return 1;
   }

   @Override
   public int getTickDelay(final LevelReader level) {
      return 5;
   }

   @Override
   public boolean canBeReplacedWith(final FluidState state, final BlockGetter level, final BlockPos pos, final FluidState other, final Direction direction) {
      return direction == Direction.DOWN && !other.is(FluidTags.WATER);
   }
}
