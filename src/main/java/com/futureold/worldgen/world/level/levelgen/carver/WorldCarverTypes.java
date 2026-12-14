// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.carver.WorldCarverTypes (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.carver;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.WritableRegistry;

public interface WorldCarverTypes {
   static void bootstrap(final WritableRegistry<MapCodec<? extends WorldCarver>> registry) {
      Registry.register(registry, "cave", CaveWorldCarver.MAP_CODEC);
      Registry.register(registry, "canyon", CanyonWorldCarver.MAP_CODEC);
   }
}
