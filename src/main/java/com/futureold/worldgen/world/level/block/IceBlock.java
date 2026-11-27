// Ported from Minecraft 26.3: net.minecraft.world.level.block.IceBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class IceBlock extends HalfTransparentBlock {
   public IceBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   public static BlockState meltsInto() {
      return Blocks.WATER.defaultBlockState();
   }
}
