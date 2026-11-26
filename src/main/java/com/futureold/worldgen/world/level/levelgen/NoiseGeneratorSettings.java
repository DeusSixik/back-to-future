// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.NoiseGeneratorSettings (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunction;
import com.futureold.worldgen.world.level.levelgen.material.rule.MaterialRule;

public record NoiseGeneratorSettings(
   NoiseSettings noiseSettings,
   BlockState defaultBlock,
   BlockState defaultFluid,
   NoiseRouter noiseRouter,
   Holder<MaterialRule> materialRule,
   List<SpawnTargetPoint> spawnTarget,
   int seaLevel,
   @Deprecated boolean disableMobGeneration,
   Optional<Aquifer.Config> aquifers,
   boolean useLegacyRandomSource,
   NoiseGeneratorSettings.DebugFunctions debugFunctions
) {
   public static final Codec<NoiseGeneratorSettings> DIRECT_CODEC = RecordCodecBuilder.create(
      i -> i.group(
            NoiseSettings.CODEC.fieldOf("noise").forGetter(NoiseGeneratorSettings::noiseSettings),
            BlockState.CODEC.fieldOf("default_block").forGetter(NoiseGeneratorSettings::defaultBlock),
            BlockState.CODEC.fieldOf("default_fluid").forGetter(NoiseGeneratorSettings::defaultFluid),
            NoiseRouter.CODEC.fieldOf("noise_router").forGetter(NoiseGeneratorSettings::noiseRouter),
            MaterialRule.HOLDER_CODEC.fieldOf("material_rule").forGetter(NoiseGeneratorSettings::materialRule),
            SpawnTargetPoint.CODEC.listOf().fieldOf("spawn_target").forGetter(NoiseGeneratorSettings::spawnTarget),
            Codec.INT.fieldOf("sea_level").forGetter(NoiseGeneratorSettings::seaLevel),
            Codec.BOOL.fieldOf("disable_mob_generation").forGetter(NoiseGeneratorSettings::disableMobGeneration),
            Aquifer.Config.CODEC.optionalFieldOf("aquifers").forGetter(NoiseGeneratorSettings::aquifers),
            Codec.BOOL.fieldOf("legacy_random_source").forGetter(NoiseGeneratorSettings::useLegacyRandomSource),
            NoiseGeneratorSettings.DebugFunctions.CODEC
               .optionalFieldOf("debug_functions", NoiseGeneratorSettings.DebugFunctions.EMPTY)
               .forGetter(NoiseGeneratorSettings::debugFunctions)
         )
         .apply(i, NoiseGeneratorSettings::new)
   );
   public static final Codec<Holder<NoiseGeneratorSettings>> CODEC = RegistryCodecs.holder(Registries.NOISE_SETTINGS, DIRECT_CODEC);
   public static final ResourceKey<NoiseGeneratorSettings> OVERWORLD = ResourceKey.create(
      Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("overworld")
   );
   public static final ResourceKey<NoiseGeneratorSettings> LARGE_BIOMES = ResourceKey.create(
      Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("large_biomes")
   );
   public static final ResourceKey<NoiseGeneratorSettings> AMPLIFIED = ResourceKey.create(
      Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("amplified")
   );
   public static final ResourceKey<NoiseGeneratorSettings> NETHER = ResourceKey.create(Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("nether"));
   public static final ResourceKey<NoiseGeneratorSettings> END = ResourceKey.create(Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("end"));
   public static final ResourceKey<NoiseGeneratorSettings> CAVES = ResourceKey.create(Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("caves"));
   public static final ResourceKey<NoiseGeneratorSettings> FLOATING_ISLANDS = ResourceKey.create(
      Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("floating_islands")
   );

   public WorldgenRandom.Algorithm getRandomSource() {
      return this.useLegacyRandomSource ? WorldgenRandom.Algorithm.LEGACY : WorldgenRandom.Algorithm.XOROSHIRO;
   }

   public record DebugFunctionEntry(String label, DensityFunction function) {
      public static final Codec<NoiseGeneratorSettings.DebugFunctionEntry> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               Codec.STRING.fieldOf("label").forGetter(NoiseGeneratorSettings.DebugFunctionEntry::label),
               DensityFunction.CODEC.fieldOf("function").forGetter(NoiseGeneratorSettings.DebugFunctionEntry::function)
            )
            .apply(i, NoiseGeneratorSettings.DebugFunctionEntry::new)
      );
   }

   public record DebugFunctions(List<NoiseGeneratorSettings.DebugFunctionEntry> functions) {
      public static final NoiseGeneratorSettings.DebugFunctions EMPTY = new NoiseGeneratorSettings.DebugFunctions(List.of());
      public static final Codec<NoiseGeneratorSettings.DebugFunctions> CODEC = NoiseGeneratorSettings.DebugFunctionEntry.CODEC
         .listOf()
         .xmap(NoiseGeneratorSettings.DebugFunctions::new, NoiseGeneratorSettings.DebugFunctions::functions);
   }
}
