// Ported from Minecraft 26.3: net.minecraft.world.level.NoiseColumn (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level;

import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.BlockColumn;

public final class NoiseColumn implements BlockColumn {
   private final int minY;
   private final BlockState[] column;

   public NoiseColumn(final int minY, final BlockState[] column) {
      this.minY = minY;
      this.column = column;
   }

   @Override
   public BlockState getBlock(final int blockY) {
      int yIndex = blockY - this.minY;
      return yIndex >= 0 && yIndex < this.column.length ? this.column[yIndex] : Blocks.AIR.defaultBlockState();
   }

   @Override
   public void setBlock(final int blockY, final BlockState state) {
      int yIndex = blockY - this.minY;
      if (yIndex >= 0 && yIndex < this.column.length) {
         this.column[yIndex] = state;
      } else {
         throw new IllegalArgumentException("Outside of column height: " + blockY);
      }
   }
}
