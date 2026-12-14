// Ported from Minecraft 26.4: net.minecraft.world.level.block.MultifaceSpreadeableBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public abstract class MultifaceSpreadeableBlock extends MultifaceBlock {
   public MultifaceSpreadeableBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   public abstract MultifaceSpreader getSpreader();
}
