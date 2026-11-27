// Ported from Minecraft 26.3: net.minecraft.world.level.block.RootedDirtBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class RootedDirtBlock extends Block implements BonemealableBlock {
   public RootedDirtBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
      return level.getBlockState(pos.below()).isAir() && level.isInsideBuildHeight(pos.below());
   }

   @Override
   public BlockPos getParticlePos(final BlockPos blockPos) {
      return blockPos.below();
   }
}
