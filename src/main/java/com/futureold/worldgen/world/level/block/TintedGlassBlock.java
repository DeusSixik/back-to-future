// Ported from Minecraft 26.3: net.minecraft.world.level.block.TintedGlassBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class TintedGlassBlock extends TransparentBlock {
   public TintedGlassBlock(final BlockBehaviour.Properties properties) {
      super(properties);
   }

   @Override
   protected boolean propagatesSkylightDown(final BlockState state) {
      return false;
   }

   @Override
   protected int getLightDampening(final BlockState state) {
      return 15;
   }
}
