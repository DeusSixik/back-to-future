// Ported from Minecraft 26.4: net.minecraft.world.level.chunk.CarverOutput (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.chunk;

public interface CarverOutput {
   void carve(int x, int y, int z);

   int minY();

   int maxY();
}
