// Ported from Minecraft 26.3: net.minecraft.world.level.block.SandBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.util.ColorRGBA;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;

public class SandBlock extends ColoredFallingBlock {
   public SandBlock(final ColorRGBA dustColor, final BlockBehaviour.Properties properties) {
      super(dustColor, properties);
   }
}
