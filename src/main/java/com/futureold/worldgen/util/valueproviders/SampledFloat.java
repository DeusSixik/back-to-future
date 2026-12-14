// Ported from Minecraft 26.4: net.minecraft.util.valueproviders.SampledFloat (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.util.valueproviders;

import com.futureold.worldgen.util.RandomSource;

public interface SampledFloat {
   float sample(final RandomSource random);
}
