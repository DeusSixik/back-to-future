// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.NoiseChunk (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen;

import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.util.context.ContextMap;
import com.futureold.worldgen.world.level.levelgen.blending.Blender;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityBufferPool;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensitySamplerSet;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityVolume;
import com.futureold.worldgen.world.level.levelgen.densityfunction.SamplerContext;
import com.futureold.worldgen.annotations.Nullable;

public class NoiseChunk implements AutoCloseable {
   private final RandomState randomState;
   private final DensityVolume volume;
   private final Aquifer aquifer;
   private final DensityBufferPool bufferPool;
   private final DensitySamplerSet cachingSamplers;

   public NoiseChunk(
      final RandomState randomState,
      final @Nullable Beardifier beardifier,
      final NoiseGeneratorSettings settings,
      final Aquifer.FluidPicker globalFluidPicker,
      final Blender blender,
      final DensityVolume volume
   ) {
      this.randomState = randomState;
      this.volume = volume;
      this.bufferPool = randomState.acquireDensityBufferPool();
      ContextMap.Builder samplerUserFields = ContextMap.builder().set(Beardifier.CONTEXT_KEY, beardifier);
      if (!blender.isEmpty()) {
         Blender.OutputBuffer blendBuffer = blender.blendOffsetAndFactor(volume);
         samplerUserFields.set(Blender.CONTEXT_KEY, blender)
            .set(Blender.ALPHA_KEY, blendBuffer.createAlphaSampler())
            .set(Blender.OFFSET_KEY, blendBuffer.createOffsetSampler());
      }

      this.cachingSamplers = randomState.samplersWithContext(
         SamplerContext.builder().setUserFields(samplerUserFields.build()).useBufferArena(this.bufferPool).enableCaches().build()
      );
      if (settings.aquifers().isPresent()) {
         this.aquifer = settings.aquifers()
            .get()
            .create(this.cachingSamplers, randomState.getOrCreateRandomFactory(Identifier.withDefaultNamespace("aquifer")), volume, globalFluidPicker);
      } else {
         this.aquifer = Aquifer.createDisabled(globalFluidPicker);
      }
   }

   public DensityVolume volume() {
      return this.volume;
   }

   public Aquifer aquifer() {
      return this.aquifer;
   }

   public DensitySamplerSet cachingSamplers() {
      return this.cachingSamplers;
   }

   @Override
   public void close() {
      this.randomState.releaseDensityBufferPool(this.bufferPool);
   }
}
