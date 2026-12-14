// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.util.StringRepresentable;

public enum LiquidSettings implements StringRepresentable {
   IGNORE_WATERLOGGING("ignore_waterlogging"),
   APPLY_WATERLOGGING("apply_waterlogging");

   public static final Codec<LiquidSettings> CODEC = StringRepresentable.fromValues(LiquidSettings::values);
   private final String name;

   LiquidSettings(final String name) {
      this.name = name;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }
}
