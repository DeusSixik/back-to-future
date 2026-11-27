// Ported from Minecraft 26.3: net.minecraft.world.level.block.DropperBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.logging.Logger;

public class DropperBlock extends DispenserBlock {
   private static final Logger LOGGER = LogUtils.getLogger();

   public DropperBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }
}
