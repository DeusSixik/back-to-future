// Ported from Minecraft 26.4: net.minecraft.world.level.block.BrittleIceBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class BrittleIceBlock extends CrackingIceBlock {
   private static final int TICK_DELAY = 24;

   public BrittleIceBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected int getTickDelay(final RandomSource random) {
      return 24;
   }

   @Override
   public BlockState meltsInto() {
      return Blocks.AIR.defaultBlockState();
   }
}
