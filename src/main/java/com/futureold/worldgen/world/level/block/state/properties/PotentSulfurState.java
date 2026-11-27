// Ported from Minecraft 26.3: net.minecraft.world.level.block.state.properties.PotentSulfurState (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state.properties;

import com.futureold.worldgen.util.StringRepresentable;

public enum PotentSulfurState implements StringRepresentable {
   DRY("dry"),
   WET("wet"),
   DORMANT("dormant"),
   ERUPTING("erupting"),
   CONTINUOUS("continuous");

   private final String name;

   PotentSulfurState(final String name) {
      this.name = name;
   }

   @Override
   public String toString() {
      return this.name;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }
}
