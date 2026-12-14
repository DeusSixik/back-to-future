// Ported from Minecraft 26.4: net.minecraft.world.level.block.WitherWallSkullBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class WitherWallSkullBlock extends WallSkullBlock {
   protected WitherWallSkullBlock(final BlockBehaviour.Properties properties) {
      super(SkullBlock.Types.WITHER_SKELETON, properties);
   }
}
