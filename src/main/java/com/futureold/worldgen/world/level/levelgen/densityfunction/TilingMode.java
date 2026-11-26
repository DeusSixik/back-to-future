// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.densityfunction.TilingMode (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.densityfunction;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.util.StringRepresentable;

public enum TilingMode implements StringRepresentable {
   CLAMP_TO_EDGE("clamp_to_edge"),
   REPEAT("repeat"),
   MIRRORED_REPEAT("mirrored_repeat");

   public static final Codec<TilingMode> CODEC = StringRepresentable.fromEnum(TilingMode::values);
   private final String name;

   TilingMode(final String name) {
      this.name = name;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }
}
