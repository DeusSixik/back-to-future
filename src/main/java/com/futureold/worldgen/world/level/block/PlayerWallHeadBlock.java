// Ported from Minecraft 26.4: net.minecraft.world.level.block.PlayerWallHeadBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class PlayerWallHeadBlock extends WallSkullBlock {
   protected PlayerWallHeadBlock(final BlockBehaviour.Properties properties) {
      super(SkullBlock.Types.PLAYER, properties);
   }
}
