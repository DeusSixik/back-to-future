// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.blockpredicates.MatchingBiomesPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.biome.Biome;

public class MatchingBiomesPredicate implements BlockPredicate {
   public static final MapCodec<MatchingBiomesPredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(RegistryCodecs.holderSet(Registries.BIOME).fieldOf("biomes").forGetter(c -> c.biomes)).apply(i, MatchingBiomesPredicate::new)
   );
   private final HolderSet<Biome> biomes;

   public MatchingBiomesPredicate(final HolderSet<Biome> biomes) {
      this.biomes = biomes;
   }

   public boolean test(final LevelAccessor worldGenLevel, final BlockPos blockPos) {
      return this.biomes.contains(worldGenLevel.getBiome(blockPos));
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.MATCHING_BIOMES;
   }
}
