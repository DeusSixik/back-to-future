// Ported from Minecraft 26.4: net.minecraft.world.level.biome.BiomeResolver (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.biome;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;

@FunctionalInterface
public interface BiomeResolver {
   Holder<Biome> getBiome(int x, int y, int z);

   default Holder<Biome> getBiome(final BlockPos pos) {
      return this.getBiome(pos.getX(), pos.getY(), pos.getZ());
   }
}
