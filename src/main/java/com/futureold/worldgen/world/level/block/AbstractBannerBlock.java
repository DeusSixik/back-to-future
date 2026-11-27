// Ported from Minecraft 26.3: net.minecraft.world.level.block.AbstractBannerBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.item.DyeColor;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public abstract class AbstractBannerBlock extends BaseEntityBlock {
   private final DyeColor color;

   protected AbstractBannerBlock(final DyeColor color, final BlockBehaviour.Properties properties) {
      super(properties);
      this.color = color;
   }

   @Override
   public boolean isPossibleToRespawnInThis(final BlockState state) {
      return true;
   }

   public DyeColor getColor() {
      return this.color;
   }
}
