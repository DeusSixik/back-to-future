// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.Heightmap;

public record SurfaceWaterDepthFilter(int maxWaterDepth) implements PlacementFilter {
   public static final MapCodec<SurfaceWaterDepthFilter> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Codec.INT.fieldOf("max_water_depth").forGetter(SurfaceWaterDepthFilter::maxWaterDepth)).apply(i, SurfaceWaterDepthFilter::new)
   );

   public static SurfaceWaterDepthFilter forMaxDepth(final int maxWaterDepth) {
      return new SurfaceWaterDepthFilter(maxWaterDepth);
   }

   @Override
   public boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos origin) {
      int yOceanFloor = context.getHeight(Heightmap.Types.OCEAN_FLOOR, origin.getX(), origin.getZ());
      int ySurfaceFloor = context.getHeight(Heightmap.Types.WORLD_SURFACE, origin.getX(), origin.getZ());
      return ySurfaceFloor - yOceanFloor <= this.maxWaterDepth;
   }

   @Override
   public MapCodec<SurfaceWaterDepthFilter> codec() {
      return CODEC;
   }
}
