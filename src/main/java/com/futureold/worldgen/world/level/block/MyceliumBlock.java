// Ported from Minecraft 26.3: net.minecraft.world.level.block.MyceliumBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.references.BlockItemIds;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class MyceliumBlock extends SpreadingSnowyBlock {
   public MyceliumBlock(final BlockBehaviour.Properties properties) {
      super(properties, BlockItemIds.DIRT.block());
   }
}
