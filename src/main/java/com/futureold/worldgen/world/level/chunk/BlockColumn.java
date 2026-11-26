// Ported from Minecraft 26.3: net.minecraft.world.level.chunk.BlockColumn (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.chunk;

import com.futureold.worldgen.world.level.block.state.BlockState;

public interface BlockColumn {
   BlockState getBlock(final int blockY);

   void setBlock(final int blockY, final BlockState state);
}
