// Ported from Minecraft 26.3: net.minecraft.world.level.EmptyBlockGetter (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;

public enum EmptyBlockGetter implements BlockGetter {
   INSTANCE;

   @Override
   public BlockState getBlockState(final BlockPos pos) {
      return Blocks.AIR.defaultBlockState();
   }

   @Override
   public FluidState getFluidState(final BlockPos pos) {
      return Fluids.EMPTY.defaultFluidState();
   }

   @Override
   public int getMinY() {
      return 0;
   }

   @Override
   public int getHeight() {
      return 0;
   }
}
