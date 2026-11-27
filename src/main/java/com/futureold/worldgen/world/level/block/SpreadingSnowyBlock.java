// Ported from Minecraft 26.3: net.minecraft.world.level.block.SpreadingSnowyBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.tags.FluidTags;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.lighting.LightEngine;

public abstract class SpreadingSnowyBlock extends SnowyBlock {
   private final ResourceKey<Block> baseBlock;

   protected SpreadingSnowyBlock(final BlockBehaviour.Properties properties, final ResourceKey<Block> baseBlock) {
      super(properties);
      this.baseBlock = baseBlock;
   }

   private static boolean canStayAlive(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockPos above = pos.above();
      BlockState aboveState = level.getBlockState(above);
      if (aboveState.is(Blocks.SNOW) && aboveState.getValue(SnowLayerBlock.LAYERS) == 1) {
         return true;
      }

      if (aboveState.getFluidState().isFull()) {
         return false;
      }

      int lightDampeningTopFace = LightEngine.getLightDampeningInto(state, aboveState, Direction.UP, aboveState.getLightDampening());
      return lightDampeningTopFace < 15;
   }

   private static boolean canPropagate(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockPos above = pos.above();
      return canStayAlive(state, level, pos) && !level.getFluidState(above).is(FluidTags.WATER);
   }
}
