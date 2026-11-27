// Ported from Minecraft 26.3: net.minecraft.world.level.block.ColoredFallingBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.util.ColorRGBA;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class ColoredFallingBlock extends FallingBlock {
   protected final ColorRGBA dustColor;

   public ColoredFallingBlock(final ColorRGBA dustColor, final BlockBehaviour.Properties properties) {
      super(properties);
      this.dustColor = dustColor;
   }
}
