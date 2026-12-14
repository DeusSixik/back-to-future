// Ported from Minecraft 26.4: net.minecraft.world.level.block.state.properties.BedPart (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block.state.properties;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.util.StringRepresentable;

public enum BedPart implements StringRepresentable {
   HEAD("head"),
   FOOT("foot");

   public static final Codec<BedPart> CODEC = StringRepresentable.fromEnum(BedPart::values);
   private final String name;

   BedPart(final String name) {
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
