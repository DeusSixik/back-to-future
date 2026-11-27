// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.placement.BiomeFilter (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.biome.Biome;

public class BiomeFilter implements PlacementFilter {
   private static final BiomeFilter INSTANCE = new BiomeFilter();
   public static final MapCodec<BiomeFilter> CODEC = MapCodec.unit(() -> INSTANCE);

   private BiomeFilter() {
   }

   public static BiomeFilter biome() {
      return INSTANCE;
   }

   @Override
   public boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos origin) {
      PlacedFeature feature = context.topFeature()
         .orElseThrow(() -> new IllegalStateException("Tried to biome check an unregistered feature, or a feature that should not restrict the biome"));
      Holder<Biome> biome = context.getLevel().getBiome(origin);
      return context.generator().getBiomeGenerationSettings(biome).hasFeature(feature);
   }

   @Override
   public MapCodec<BiomeFilter> codec() {
      return CODEC;
   }
}
