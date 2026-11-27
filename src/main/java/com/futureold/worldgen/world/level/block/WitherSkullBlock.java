// Ported from Minecraft 26.3: net.minecraft.world.level.block.WitherSkullBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class WitherSkullBlock extends SkullBlock {

   protected WitherSkullBlock(final BlockBehaviour.Properties properties) {
      super(SkullBlock.Types.WITHER_SKELETON, properties);
   }
}
