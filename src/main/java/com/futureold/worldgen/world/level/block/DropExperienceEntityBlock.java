// Ported from Minecraft 26.4: net.minecraft.world.level.block.DropExperienceEntityBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public abstract class DropExperienceEntityBlock extends BaseEntityBlock {
   private final IntProvider xpRange;

   protected DropExperienceEntityBlock(final IntProvider xpRange, final BlockBehaviour.Properties properties) {
      super(properties);
      this.xpRange = xpRange;
   }
}
