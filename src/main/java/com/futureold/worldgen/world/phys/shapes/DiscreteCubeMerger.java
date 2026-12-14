// Ported from Minecraft 26.4: net.minecraft.world.phys.shapes.DiscreteCubeMerger (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.phys.shapes;

import com.google.common.math.IntMath;
import com.futureold.worldgen.fastutil.doubles.DoubleList;

public final class DiscreteCubeMerger implements IndexMerger {
   private final CubePointRange result;
   private final int firstDiv;
   private final int secondDiv;

   DiscreteCubeMerger(final int firstSize, final int secondSize) {
      this.result = new CubePointRange((int)Shapes.lcm(firstSize, secondSize));
      int gcd = IntMath.gcd(firstSize, secondSize);
      this.firstDiv = firstSize / gcd;
      this.secondDiv = secondSize / gcd;
   }

   @Override
   public boolean forMergedIndexes(final IndexMerger.IndexConsumer consumer) {
      int size = this.result.size() - 1;

      for (int i = 0; i < size; i++) {
         if (!consumer.merge(i / this.secondDiv, i / this.firstDiv, i)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public int size() {
      return this.result.size();
   }

   @Override
   public DoubleList getList() {
      return this.result;
   }
}
