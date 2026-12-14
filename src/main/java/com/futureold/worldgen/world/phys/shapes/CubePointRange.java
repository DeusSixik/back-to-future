// Ported from Minecraft 26.4: net.minecraft.world.phys.shapes.CubePointRange (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.phys.shapes;

import com.futureold.worldgen.fastutil.doubles.AbstractDoubleList;

public class CubePointRange extends AbstractDoubleList {
   private final int parts;

   public CubePointRange(final int parts) {
      if (parts <= 0) {
         throw new IllegalArgumentException("Need at least 1 part");
      }

      this.parts = parts;
   }

   public double getDouble(final int index) {
      return (double)index / this.parts;
   }

   public int size() {
      return this.parts + 1;
   }
}
