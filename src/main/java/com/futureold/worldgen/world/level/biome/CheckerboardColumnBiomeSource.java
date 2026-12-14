// Ported from Minecraft 26.4: net.minecraft.world.level.biome.CheckerboardColumnBiomeSource (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.biome;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;

public class CheckerboardColumnBiomeSource extends BiomeSource implements NoiseBiomeResolver {
   public static final MapCodec<CheckerboardColumnBiomeSource> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Biome.LIST_CODEC.fieldOf("biomes").forGetter(s -> s.allowedBiomes), Codec.intRange(0, 62).optionalFieldOf("scale", 2).forGetter(s -> s.size))
         .apply(i, CheckerboardColumnBiomeSource::new)
   );
   private final HolderSet<Biome> allowedBiomes;
   private final int bitShift;
   private final int size;

   public CheckerboardColumnBiomeSource(final HolderSet<Biome> allowedBiomes, final int size) {
      this.allowedBiomes = allowedBiomes;
      this.bitShift = size + 2;
      this.size = size;
   }

   @Override
   protected Stream<Holder<Biome>> collectPossibleBiomes() {
      return this.allowedBiomes.stream();
   }

   @Override
   public NoiseBiomeResolver createResolver(final Climate.Sampler sampler) {
      return this;
   }

   @Override
   protected MapCodec<CheckerboardColumnBiomeSource> codec() {
      return CODEC;
   }

   @Override
   public Holder<Biome> getNoiseBiome(final int quartX, final int quartY, final int quartZ) {
      return this.allowedBiomes.get(Math.floorMod((quartX >> this.bitShift) + (quartZ >> this.bitShift), this.allowedBiomes.size()));
   }
}
