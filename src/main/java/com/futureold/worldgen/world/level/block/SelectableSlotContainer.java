// Ported from Minecraft 26.4: net.minecraft.world.level.block.SelectableSlotContainer (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.util.Mth;

public interface SelectableSlotContainer {
   int getRows();

   int getColumns();

   private static int getSection(final float relativeCoordinate, final int maxSections) {
      float targetedPixel = relativeCoordinate * 16.0F;
      float sectionSize = 16.0F / maxSections;
      return Math.clamp(Mth.floor(targetedPixel / sectionSize), 0, maxSections - 1);
   }
}
