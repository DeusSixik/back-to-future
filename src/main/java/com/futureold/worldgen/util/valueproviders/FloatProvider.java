// Ported from Minecraft 26.3: net.minecraft.util.valueproviders.FloatProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import com.futureold.worldgen.serialization.MapCodec;

public interface FloatProvider extends SampledFloat {
   float min();

   float max();

   MapCodec<? extends FloatProvider> codec();
}
