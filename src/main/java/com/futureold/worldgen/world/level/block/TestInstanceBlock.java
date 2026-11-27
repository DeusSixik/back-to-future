// Ported from Minecraft 26.3: net.minecraft.world.level.block.TestInstanceBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class TestInstanceBlock extends BaseEntityBlock implements GameMasterBlock {
   public TestInstanceBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }
}
