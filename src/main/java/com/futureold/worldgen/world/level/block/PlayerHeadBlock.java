// Ported from Minecraft 26.3: net.minecraft.world.level.block.PlayerHeadBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class PlayerHeadBlock extends SkullBlock {
   protected PlayerHeadBlock(final BlockBehaviour.Properties properties) {
      super(SkullBlock.Types.PLAYER, properties);
   }
}
