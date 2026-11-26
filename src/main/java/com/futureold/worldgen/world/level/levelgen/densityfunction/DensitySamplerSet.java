// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.densityfunction;

@FunctionalInterface
public interface DensitySamplerSet {
   DensitySampler.Bound get(DensityFunction function);

   default float sampleValue(final DensityFunction function, final int blockX, final int blockY, final int blockZ) {
      return this.get(function).sampleValue(blockX, blockY, blockZ);
   }
}
