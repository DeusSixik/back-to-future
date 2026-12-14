// Ported from Minecraft 26.4: net.minecraft.util.valueproviders.IntProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.util.RandomSource;

public interface IntProvider {
   int sample(RandomSource random);

   int minInclusive();

   int maxInclusive();

   MapCodec<? extends IntProvider> codec();
}
