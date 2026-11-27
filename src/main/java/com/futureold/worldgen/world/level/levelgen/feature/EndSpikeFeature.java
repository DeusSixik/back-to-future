// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.EndSpikeFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Lists;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.fastutil.ints.IntArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.SectionPos;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.dimension.DimensionType;
import com.futureold.worldgen.world.phys.AABB;

public record EndSpikeFeature(List<EndSpikeFeature.EndSpike> spikes, boolean crystalInvulnerable, Optional<BlockPos> crystalBeamTarget) implements Feature {
   private static final int NUMBER_OF_SPIKES = 10;
   private static final int SPIKE_DISTANCE = 42;
   private static final LoadingCache<Long, List<EndSpikeFeature.EndSpike>> SPIKE_CACHE = CacheBuilder.newBuilder()
      .expireAfterWrite(5L, TimeUnit.MINUTES)
      .build(new EndSpikeFeature.SpikeCacheLoader());
   public static final MapCodec<EndSpikeFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            EndSpikeFeature.EndSpike.CODEC.listOf().fieldOf("spikes").forGetter(EndSpikeFeature::spikes),
            Codec.BOOL.optionalFieldOf("crystal_invulnerable", false).forGetter(EndSpikeFeature::crystalInvulnerable),
            BlockPos.CODEC.optionalFieldOf("crystal_beam_target").forGetter(EndSpikeFeature::crystalBeamTarget)
         )
         .apply(i, EndSpikeFeature::new)
   );

   public static List<EndSpikeFeature.EndSpike> getSpikesForLevel(final WorldGenLevel level) {
      RandomSource random = RandomSource.createThreadLocalInstance(level.getSeed());
      long key = random.nextLong() & 65535L;
      return (List<EndSpikeFeature.EndSpike>)SPIKE_CACHE.getUnchecked(key);
   }

   @Override
   public MapCodec<EndSpikeFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      List<EndSpikeFeature.EndSpike> spikes = this.spikes;
      if (spikes.isEmpty()) {
         spikes = getSpikesForLevel(level);
      }

      for (EndSpikeFeature.EndSpike spike : spikes) {
         if (spike.isCenterWithinChunk(origin)) {
         }
      }

      return true;
   }

   public static class EndSpike {
      public static final Codec<EndSpikeFeature.EndSpike> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               Codec.INT.optionalFieldOf("centerX", 0).forGetter(s -> s.centerX),
               Codec.INT.optionalFieldOf("centerZ", 0).forGetter(s -> s.centerZ),
               Codec.INT.optionalFieldOf("radius", 0).forGetter(s -> s.radius),
               Codec.INT.optionalFieldOf("height", 0).forGetter(s -> s.height),
               Codec.BOOL.optionalFieldOf("guarded", false).forGetter(s -> s.guarded)
            )
            .apply(i, EndSpikeFeature.EndSpike::new)
      );
      private final int centerX;
      private final int centerZ;
      private final int radius;
      private final int height;
      private final boolean guarded;
      private final AABB topBoundingBox;

      public EndSpike(final int centerX, final int centerZ, final int radius, final int height, final boolean guarded) {
         this.centerX = centerX;
         this.centerZ = centerZ;
         this.radius = radius;
         this.height = height;
         this.guarded = guarded;
         this.topBoundingBox = new AABB(centerX - radius, DimensionType.MIN_Y, centerZ - radius, centerX + radius, DimensionType.MAX_Y, centerZ + radius);
      }

      public boolean isCenterWithinChunk(final BlockPos chunkOrigin) {
         return SectionPos.blockToSectionCoord(chunkOrigin.getX()) == SectionPos.blockToSectionCoord(this.centerX)
            && SectionPos.blockToSectionCoord(chunkOrigin.getZ()) == SectionPos.blockToSectionCoord(this.centerZ);
      }

      public int getCenterX() {
         return this.centerX;
      }

      public int getCenterZ() {
         return this.centerZ;
      }

      public int getRadius() {
         return this.radius;
      }

      public int getHeight() {
         return this.height;
      }

      public boolean isGuarded() {
         return this.guarded;
      }

      public AABB getTopBoundingBox() {
         return this.topBoundingBox;
      }
   }

   private static class SpikeCacheLoader extends CacheLoader<Long, List<EndSpikeFeature.EndSpike>> {
      public List<EndSpikeFeature.EndSpike> load(final Long seed) {
         IntArrayList sizes = Util.toShuffledList(IntStream.range(0, 10), RandomSource.createThreadLocalInstance(seed));
         List<EndSpikeFeature.EndSpike> result = Lists.newArrayList();

         for (int i = 0; i < 10; i++) {
            int x = Mth.floor(42.0 * Math.cos(2.0 * (-Math.PI + (Math.PI / 10) * i)));
            int z = Mth.floor(42.0 * Math.sin(2.0 * (-Math.PI + (Math.PI / 10) * i)));
            int size = sizes.get(i);
            int radius = 2 + size / 3;
            int height = 76 + size * 3;
            boolean guarded = size == 1 || size == 2;
            result.add(new EndSpikeFeature.EndSpike(x, z, radius, height, guarded));
         }

         return result;
      }
   }
}
