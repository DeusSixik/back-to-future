// Ported from Minecraft 26.4: net.minecraft.world.level.block.DropExperienceBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class DropExperienceBlock extends Block {
   private final IntProvider xpRange;

   public DropExperienceBlock(final IntProvider xpRange, final BlockBehaviour.Properties properties) {
      super(properties);
      this.xpRange = xpRange;
   }
}
