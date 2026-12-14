// Ported from Minecraft 26.4: net.minecraft.world.level.biome.MultiNoiseBiomeSource (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.biome;

import com.futureold.worldgen.datafixers.util.Either;
import com.futureold.worldgen.datafixers.util.Pair;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.Lifecycle;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.QuartPos;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.VisibleForDebug;
import com.futureold.worldgen.world.level.levelgen.NoiseRouterData;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityBuffer;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityVolume;

public class MultiNoiseBiomeSource extends BiomeSource {
   private static final MapCodec<Holder<Biome>> ENTRY_CODEC = Biome.CODEC.fieldOf("biome");
   public static final MapCodec<Climate.ParameterList<Holder<Biome>>> DIRECT_CODEC = Climate.ParameterList.codec(ENTRY_CODEC).fieldOf("biomes");
   private static final MapCodec<Holder<MultiNoiseBiomeSourceParameterList>> PRESET_CODEC = MultiNoiseBiomeSourceParameterList.CODEC
      .fieldOf("preset")
      .withLifecycle(Lifecycle.stable());
   public static final MapCodec<MultiNoiseBiomeSource> CODEC = Codec.mapEither(DIRECT_CODEC, PRESET_CODEC).xmap(MultiNoiseBiomeSource::new, o -> o.parameters);
   private final Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> parameters;

   private MultiNoiseBiomeSource(final Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> parameters) {
      this.parameters = parameters;
   }

   public static MultiNoiseBiomeSource createFromList(final Climate.ParameterList<Holder<Biome>> parameters) {
      return new MultiNoiseBiomeSource(Either.left(parameters));
   }

   public static MultiNoiseBiomeSource createFromPreset(final Holder<MultiNoiseBiomeSourceParameterList> preset) {
      return new MultiNoiseBiomeSource(Either.right(preset));
   }

   private Climate.ParameterList<Holder<Biome>> parameters() {
      return (Climate.ParameterList<Holder<Biome>>)this.parameters
         .map(direct -> direct, preset -> ((MultiNoiseBiomeSourceParameterList)preset.value()).parameters());
   }

   @Override
   protected Stream<Holder<Biome>> collectPossibleBiomes() {
      return this.parameters().values().stream().map(Pair::getSecond);
   }

   @Override
   protected MapCodec<MultiNoiseBiomeSource> codec() {
      return CODEC;
   }

   public boolean stable(final ResourceKey<MultiNoiseBiomeSourceParameterList> expected) {
      Optional<Holder<MultiNoiseBiomeSourceParameterList>> preset = this.parameters.right();
      return preset.isPresent() && preset.get().is(expected);
   }

   @Override
   public NoiseBiomeResolver createResolver(final Climate.Sampler sampler) {
      return (quartX, quartY, quartZ) -> this.getNoiseBiome(sampler.sample(quartX, quartY, quartZ));
   }

   @Override
   public NoiseBiomeResolver createResolverForChunk(
      final Climate.Sampler sampler,
      final int minQuartX,
      final int minQuartY,
      final int minQuartZ,
      final int quartSizeX,
      final int quartSizeY,
      final int quartSizeZ
   ) {
      DensityVolume volume = new DensityVolume(
         quartSizeX, quartSizeY, quartSizeZ, QuartPos.toBlock(minQuartX), QuartPos.toBlock(minQuartY), QuartPos.toBlock(minQuartZ), 4, 4, 4
      );
      DensityBuffer temperature = DensityBuffer.createUnpooled(volume.size());
      DensityBuffer vegetation = DensityBuffer.createUnpooled(volume.size());
      DensityBuffer continents = DensityBuffer.createUnpooled(volume.size());
      DensityBuffer erosion = DensityBuffer.createUnpooled(volume.size());
      DensityBuffer depth = DensityBuffer.createUnpooled(volume.size());
      DensityBuffer ridges = DensityBuffer.createUnpooled(volume.size());
      sampler.temperature().sampleVolume(temperature, volume);
      sampler.humidity().sampleVolume(vegetation, volume);
      sampler.continentalness().sampleVolume(continents, volume);
      sampler.erosion().sampleVolume(erosion, volume);
      sampler.depth().sampleVolume(depth, volume);
      sampler.weirdness().sampleVolume(ridges, volume);
      return (quartX, quartY, quartZ) -> {
         int index = volume.indexUnchecked(quartX - minQuartX, quartY - minQuartY, quartZ - minQuartZ);
         return this.getNoiseBiome(
            Climate.target(temperature.get(index), vegetation.get(index), continents.get(index), erosion.get(index), depth.get(index), ridges.get(index))
         );
      };
   }

   @VisibleForDebug
   public Holder<Biome> getNoiseBiome(final Climate.TargetPoint target) {
      return this.parameters().findValue(target);
   }

   @Override
   public void addDebugInfo(final BiConsumer<String, String> addFact, final BlockPos feetPos, final Climate.Sampler sampler) {
      int quartX = QuartPos.fromBlock(feetPos.getX());
      int quartY = QuartPos.fromBlock(feetPos.getY());
      int quartZ = QuartPos.fromBlock(feetPos.getZ());
      Climate.TargetPoint sampleQuantized = sampler.sample(quartX, quartY, quartZ);
      float continentalness = Climate.unquantizeCoord(sampleQuantized.continentalness());
      float erosion = Climate.unquantizeCoord(sampleQuantized.erosion());
      float temperature = Climate.unquantizeCoord(sampleQuantized.temperature());
      float humidity = Climate.unquantizeCoord(sampleQuantized.humidity());
      float weirdness = Climate.unquantizeCoord(sampleQuantized.weirdness());
      double peaksAndValleys = NoiseRouterData.peaksAndValleys(weirdness);
      OverworldBiomeBuilder biomeBuilder = new OverworldBiomeBuilder();
      addFact.accept("(BB) Peaks/Valleys", OverworldBiomeBuilder.getDebugStringForPeaksAndValleys(peaksAndValleys));
      addFact.accept("(BB) Continents", biomeBuilder.getDebugStringForContinentalness(continentalness));
      addFact.accept("(BB) Erosion", biomeBuilder.getDebugStringForErosion(erosion));
      addFact.accept("(BB) Temperature", biomeBuilder.getDebugStringForTemperature(temperature));
      addFact.accept("(BB) Humidity", biomeBuilder.getDebugStringForHumidity(humidity));
   }
}
