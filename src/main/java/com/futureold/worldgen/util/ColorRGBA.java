// Ported from Minecraft 26.3: net.minecraft.util.ColorRGBA (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util;

import com.futureold.worldgen.serialization.Codec;
import java.util.HexFormat;

public record ColorRGBA(int rgba) {
   public static final Codec<ColorRGBA> CODEC = ExtraCodecs.STRING_ARGB_COLOR.xmap(ColorRGBA::new, ColorRGBA::rgba);

   @Override
   public String toString() {
      return HexFormat.of().toHexDigits(this.rgba, 8);
   }
}
