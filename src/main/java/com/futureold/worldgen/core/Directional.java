// Ported from Minecraft 26.3: net.minecraft.core.Directional (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.core;

public interface Directional {
   int getStepX();

   int getStepY();

   int getStepZ();

   Vec3i getStep();
}
