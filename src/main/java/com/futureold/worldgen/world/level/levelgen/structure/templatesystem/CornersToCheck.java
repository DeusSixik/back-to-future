// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.CornersToCheck (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.util.StringRepresentable;

public enum CornersToCheck implements StringRepresentable {
   TOP("top"),
   BOTTOM("bottom"),
   ALL("all");

   private final String name;
   public static final Codec<CornersToCheck> CODEC = StringRepresentable.fromEnum(CornersToCheck::values);

   CornersToCheck(final String name) {
      this.name = name;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }
}
