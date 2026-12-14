// Ported from Minecraft 26.4: net.minecraft.world.level.block.state.properties.DoubleBlockHalf (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state.properties;

import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.StringRepresentable;

public enum DoubleBlockHalf implements StringRepresentable {
   UPPER(Direction.DOWN),
   LOWER(Direction.UP);

   private final Direction directionToOther;

   DoubleBlockHalf(final Direction directionToOther) {
      this.directionToOther = directionToOther;
   }

   public Direction getDirectionToOther() {
      return this.directionToOther;
   }

   @Override
   public String toString() {
      return this.getSerializedName();
   }

   @Override
   public String getSerializedName() {
      return this == UPPER ? "upper" : "lower";
   }

   public DoubleBlockHalf getOtherHalf() {
      return this == UPPER ? LOWER : UPPER;
   }
}
