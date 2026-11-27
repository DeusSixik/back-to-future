// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.carver.WorldCarverTypes (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.carver;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;

public interface WorldCarverTypes {
   static MapCodec<? extends WorldCarver> bootstrap(final Registry<MapCodec<? extends WorldCarver>> registry) {
      Registry.register(registry, "cave", CaveWorldCarver.MAP_CODEC);
      return Registry.register(registry, "canyon", CanyonWorldCarver.MAP_CODEC);
   }
}
