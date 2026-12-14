// Ported from Minecraft 26.4: net.minecraft.world.level.block.IceCrystalBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class IceCrystalBlock extends AbstractCrystalClusterBlock {
   public IceCrystalBlock(final BlockBehaviour.Properties props) {
      super(7.0F, 10.0F, props);
   }
}
