// Ported from Minecraft 26.4: net.minecraft.world.phys.shapes.IndexMerger (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.phys.shapes;

import com.futureold.worldgen.fastutil.doubles.DoubleList;

public interface IndexMerger {
   DoubleList getList();

   boolean forMergedIndexes(IndexMerger.IndexConsumer consumer);

   int size();

   interface IndexConsumer {
      boolean merge(int firstIndex, int secondIndex, int resultIndex);
   }
}
