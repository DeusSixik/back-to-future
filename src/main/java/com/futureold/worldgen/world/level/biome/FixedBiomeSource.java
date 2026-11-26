// Ported from Minecraft 26.3: net.minecraft.world.level.biome.FixedBiomeSource (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.biome;

import com.google.common.collect.Sets;
import com.futureold.worldgen.datafixers.util.Pair;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.levelgen.RandomState;
import com.futureold.worldgen.annotations.Nullable;

public class FixedBiomeSource extends BiomeSource implements BiomeResolver {
   public static final MapCodec<FixedBiomeSource> CODEC = Biome.CODEC.fieldOf("biome").xmap(FixedBiomeSource::new, s -> s.biome).stable();
   private final Holder<Biome> biome;

   public FixedBiomeSource(final Holder<Biome> biome) {
      this.biome = biome;
   }

   @Override
   protected Stream<Holder<Biome>> collectPossibleBiomes() {
      return Stream.of(this.biome);
   }

   @Override
   protected MapCodec<FixedBiomeSource> codec() {
      return CODEC;
   }

   @Override
   public BiomeResolver createResolver(final Climate.Sampler sampler) {
      return this;
   }

   @Override
   public Holder<Biome> getNoiseBiome(final int quartX, final int quartY, final int quartZ) {
      return this.biome;
   }

   @Override
   public @Nullable Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(
      final int originX,
      final int originY,
      final int originZ,
      final int r,
      final int skipStep,
      final Predicate<Holder<Biome>> allowed,
      final RandomSource random,
      final boolean findClosest,
      final RandomState randomState
   ) {
      if (allowed.test(this.biome)) {
         return findClosest
            ? Pair.of(new BlockPos(originX, originY, originZ), this.biome)
            : Pair.of(new BlockPos(originX - r + random.nextInt(r * 2 + 1), originY, originZ - r + random.nextInt(r * 2 + 1)), this.biome);
      } else {
         return null;
      }
   }

   @Override
   public @Nullable Pair<BlockPos, Holder<Biome>> findClosestBiome3d(
      final BlockPos origin,
      final int searchRadius,
      final int sampleResolutionHorizontal,
      final int sampleResolutionVertical,
      final Predicate<Holder<Biome>> allowed,
      final RandomState randomState,
      final LevelReader level
   ) {
      return allowed.test(this.biome) ? Pair.of(origin.atY(Mth.clamp(origin.getY(), level.getMinY() + 1, level.getMaxY() + 1)), this.biome) : null;
   }

   @Override
   public Set<Holder<Biome>> getBiomesWithin(final int x, final int y, final int z, final int radius) {
      return Sets.newHashSet(Set.of(this.biome));
   }
}
