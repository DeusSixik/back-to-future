// Ported from Minecraft 26.3: net.minecraft.world.level.block.AbstractChestBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public abstract class AbstractChestBlock<E> extends BaseEntityBlock {

   protected AbstractChestBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }
}
