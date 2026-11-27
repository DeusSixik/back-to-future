// Ported from Minecraft 26.3: net.minecraft.world.level.block.SulfurSpikeBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class SulfurSpikeBlock extends SpeleothemBlock {
   private static final int MAX_GROWING_LENGTH = 2;

   public SulfurSpikeBlock(final BlockState blockToGrowOn, final BlockBehaviour.Properties properties) {
      super(blockToGrowOn, properties);
   }

   @Override
   protected @LevelEvent.Value int getStalactiteLandingSound() {
      return 1052;
   }

   @Override
   protected int getMaxGrowthLength() {
      return 2;
   }
}
