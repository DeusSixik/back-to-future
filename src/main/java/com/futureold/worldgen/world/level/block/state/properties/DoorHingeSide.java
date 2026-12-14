// Ported from Minecraft 26.4: net.minecraft.world.level.block.state.properties.DoorHingeSide (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state.properties;

import com.futureold.worldgen.util.StringRepresentable;

public enum DoorHingeSide implements StringRepresentable {
   LEFT,
   RIGHT;

   @Override
   public String toString() {
      return this.getSerializedName();
   }

   @Override
   public String getSerializedName() {
      return this == LEFT ? "left" : "right";
   }
}
