// Ported from Minecraft 26.4: net.minecraft.world.level.biome.NoiseBiomeResolver (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.biome;

import com.futureold.worldgen.fastutil.objects.ObjectOpenHashSet;
import java.util.Set;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.QuartPos;

@FunctionalInterface
public interface NoiseBiomeResolver {
   Holder<Biome> getNoiseBiome(final int quartX, final int quartY, final int quartZ);

   default Set<Holder<Biome>> getBiomesWithin(final int x, final int y, final int z, final int radius) {
      int x0 = QuartPos.fromBlock(x - radius);
      int y0 = QuartPos.fromBlock(y - radius);
      int z0 = QuartPos.fromBlock(z - radius);
      int x1 = QuartPos.fromBlock(x + radius);
      int y1 = QuartPos.fromBlock(y + radius);
      int z1 = QuartPos.fromBlock(z + radius);
      Set<Holder<Biome>> biomeSet = new ObjectOpenHashSet();

      for (int noiseZ = z0; noiseZ <= z1; noiseZ++) {
         for (int noiseX = x0; noiseX <= x1; noiseX++) {
            for (int noiseY = y0; noiseY <= y1; noiseY++) {
               biomeSet.add(this.getNoiseBiome(noiseX, noiseY, noiseZ));
            }
         }
      }

      return biomeSet;
   }
}
