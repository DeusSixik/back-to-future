// Ported from Minecraft 26.3: net.minecraft.world.level.biome.BiomeSources (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.biome;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;

public class BiomeSources {
   public static MapCodec<? extends BiomeSource> bootstrap(final Registry<MapCodec<? extends BiomeSource>> registry) {
      Registry.register(registry, "fixed", FixedBiomeSource.CODEC);
      Registry.register(registry, "multi_noise", MultiNoiseBiomeSource.CODEC);
      Registry.register(registry, "checkerboard", CheckerboardColumnBiomeSource.CODEC);
      return Registry.register(registry, "the_end", TheEndBiomeSource.CODEC);
   }
}
