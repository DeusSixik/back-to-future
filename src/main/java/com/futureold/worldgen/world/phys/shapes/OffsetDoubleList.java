// Ported from Minecraft 26.4: net.minecraft.world.phys.shapes.OffsetDoubleList (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.phys.shapes;

import com.futureold.worldgen.fastutil.doubles.AbstractDoubleList;
import com.futureold.worldgen.fastutil.doubles.DoubleList;

public class OffsetDoubleList extends AbstractDoubleList {
   private final DoubleList delegate;
   private final double offset;

   public OffsetDoubleList(final DoubleList delegate, final double offset) {
      this.delegate = delegate;
      this.offset = offset;
   }

   public double getDouble(final int index) {
      return this.delegate.getDouble(index) + this.offset;
   }

   public int size() {
      return this.delegate.size();
   }
}
