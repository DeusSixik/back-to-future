// Ported from Minecraft 26.3: net.minecraft.util.Unit (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;

public enum Unit {
   INSTANCE;

   public static final Codec<Unit> CODEC = MapCodec.unitCodec(INSTANCE);
}
