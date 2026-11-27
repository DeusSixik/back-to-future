// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.placement.SurfaceRelativeThresholdFilter (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.Heightmap;

public record SurfaceRelativeThresholdFilter(Heightmap.Types heightmap, int minInclusive, int maxInclusive) implements PlacementFilter {
   public static final MapCodec<SurfaceRelativeThresholdFilter> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Heightmap.Types.CODEC.fieldOf("heightmap").forGetter(SurfaceRelativeThresholdFilter::heightmap),
            Codec.INT.optionalFieldOf("min_inclusive", Integer.MIN_VALUE).forGetter(SurfaceRelativeThresholdFilter::minInclusive),
            Codec.INT.optionalFieldOf("max_inclusive", Integer.MAX_VALUE).forGetter(SurfaceRelativeThresholdFilter::maxInclusive)
         )
         .apply(i, SurfaceRelativeThresholdFilter::new)
   );

   public static SurfaceRelativeThresholdFilter of(final Heightmap.Types heightmap, final int minInclusive, final int maxInclusive) {
      return new SurfaceRelativeThresholdFilter(heightmap, minInclusive, maxInclusive);
   }

   @Override
   public boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos origin) {
      long surfaceY = context.getHeight(this.heightmap, origin.getX(), origin.getZ());
      long minY = surfaceY + this.minInclusive;
      long maxY = surfaceY + this.maxInclusive;
      return minY <= origin.getY() && origin.getY() <= maxY;
   }

   @Override
   public MapCodec<SurfaceRelativeThresholdFilter> codec() {
      return CODEC;
   }
}
