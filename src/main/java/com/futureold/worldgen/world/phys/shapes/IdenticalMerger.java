// Ported from Minecraft 26.3: net.minecraft.world.phys.shapes.IdenticalMerger (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.phys.shapes;

import com.futureold.worldgen.fastutil.doubles.DoubleList;

public class IdenticalMerger implements IndexMerger {
   private final DoubleList coords;

   public IdenticalMerger(final DoubleList coords) {
      this.coords = coords;
   }

   @Override
   public boolean forMergedIndexes(final IndexMerger.IndexConsumer consumer) {
      int size = this.coords.size() - 1;

      for (int i = 0; i < size; i++) {
         if (!consumer.merge(i, i, i)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public int size() {
      return this.coords.size();
   }

   @Override
   public DoubleList getList() {
      return this.coords;
   }
}
