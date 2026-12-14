// Ported from Minecraft 26.4: net.minecraft.world.level.biome.Biome (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.biome;

import com.google.common.annotations.VisibleForTesting;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.fastutil.longs.Long2FloatLinkedOpenHashMap;
import com.futureold.worldgen.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.StringRepresentable;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.attribute.EnvironmentAttributeMap;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.LightLayer;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.LiquidBlock;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.LegacyRandomSource;
import com.futureold.worldgen.world.level.levelgen.WorldgenRandom;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;
import com.futureold.worldgen.world.level.levelgen.placement.PlacementModifier;
import com.futureold.worldgen.world.level.levelgen.synth.Noise;
import com.futureold.worldgen.world.level.levelgen.synth.NoiseStack;
import com.futureold.worldgen.world.level.levelgen.synth.SimplexNoise;
import com.futureold.worldgen.world.level.material.FluidState;
import com.futureold.worldgen.world.level.material.Fluids;
import com.futureold.worldgen.annotations.Nullable;

public final class Biome {
   public static final Codec<Biome> DIRECT_CODEC = RecordCodecBuilder.create(
      i -> i.group(
            Biome.ClimateSettings.CODEC.forGetter(b -> b.climateSettings),
            EnvironmentAttributeMap.CODEC_ONLY_POSITIONAL.optionalFieldOf("attributes", EnvironmentAttributeMap.EMPTY).forGetter(b -> b.attributes),
            BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter(b -> b.specialEffects),
            BiomeGenerationSettings.CODEC.forGetter(b -> b.generationSettings)
         )
         .apply(i, Biome::new)
   );
   public static final Codec<Biome> NETWORK_CODEC = RecordCodecBuilder.create(
      i -> i.group(
            Biome.ClimateSettings.CODEC.forGetter(b -> b.climateSettings),
            EnvironmentAttributeMap.NETWORK_CODEC.optionalFieldOf("attributes", EnvironmentAttributeMap.EMPTY).forGetter(b -> b.attributes),
            BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter(b -> b.specialEffects)
         )
         .apply(i, (climateSettings, attributes, specialEffects) -> new Biome(climateSettings, attributes, specialEffects, BiomeGenerationSettings.EMPTY))
   );
   public static final Codec<Holder<Biome>> CODEC = RegistryCodecs.holder(Registries.BIOME, DIRECT_CODEC);
   public static final Codec<HolderSet<Biome>> LIST_CODEC = RegistryCodecs.holderSet(Registries.BIOME, DIRECT_CODEC);
   private static final Noise TEMPERATURE_NOISE = new SimplexNoise(new WorldgenRandom(new LegacyRandomSource(1234L)), true);
   @VisibleForTesting
   public static final Noise FROZEN_TEMPERATURE_NOISE = Util.make(
      () -> {
         WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(3456L));
         return NoiseStack.builder()
            .add(new SimplexNoise(random, true), 1.0, 0.14285715F)
            .add(new SimplexNoise(random, true), 0.5, 0.2857143F)
            .add(new SimplexNoise(random, true), 0.25, 0.5714286F)
            .build();
      }
   );
   @Deprecated(forRemoval = true)
   public static final Noise BIOME_INFO_NOISE = new SimplexNoise(new WorldgenRandom(new LegacyRandomSource(2345L)), true);
   private static final int TEMPERATURE_CACHE_SIZE = 1024;
   private final Biome.ClimateSettings climateSettings;
   private final BiomeGenerationSettings generationSettings;
   private static final InclusiveRange<Integer> ALLOWED_FEATURE_DOMAIN_XZ = new InclusiveRange<>(-16, 31);
   private final EnvironmentAttributeMap attributes;
   private final BiomeSpecialEffects specialEffects;
   private final ThreadLocal<Long2FloatLinkedOpenHashMap> temperatureCache = ThreadLocal.withInitial(() -> {
      Long2FloatLinkedOpenHashMap map = new Long2FloatLinkedOpenHashMap(1024, 0.25F) {
         protected void rehash(final int newN) {
         }
      };
      map.defaultReturnValue(Float.NaN);
      return map;
   });

   public static void validateRegistry(final Registry<Biome> registry, final Map<ResourceKey<?>, Exception> loadingErrors) {
      record PlacementError(Holder<PlacedFeature> feature, int stepIndex, int featureIndex, InclusiveRange<Integer> domain) {
      }

      List<PlacementError> placementErrors = new ArrayList<>();
      Set<Holder<PlacedFeature>> visited = new ObjectOpenHashSet();
      registry.listElements()
         .forEach(
            biome -> {
               List<HolderSet<PlacedFeature>> steps = biome.value().generationSettings.features();

               for (int stepIndex = 0; stepIndex < steps.size(); stepIndex++) {
                  int featureIndex = 0;

                  for (Holder<PlacedFeature> feature : steps.get(stepIndex)) {
                     if (!visited.add(feature)) {
                        featureIndex++;
                     } else {
                        InclusiveRange<Integer> domain = getFeaturePlacementDomainInChunk(feature);
                        if (!ALLOWED_FEATURE_DOMAIN_XZ.contains(domain)) {
                           placementErrors.add(new PlacementError(feature, stepIndex, featureIndex, domain));
                        }

                        featureIndex++;
                     }
                  }
               }

               if (!placementErrors.isEmpty()) {
                  String description = placementErrors.stream()
                     .map(error -> error.feature.getRegisteredName() + " (features[" + error.stepIndex + "][" + error.featureIndex + "]) has " + error.domain)
                     .collect(Collectors.joining(", "));
                  loadingErrors.put(
                     biome.key(),
                     new IllegalStateException(
                        "Placement(s) cover too large domain in XZ plane, must be at most " + ALLOWED_FEATURE_DOMAIN_XZ + ": " + description
                     )
                  );
                  placementErrors.clear();
               }
            }
         );
   }

   private static InclusiveRange<Integer> getFeaturePlacementDomainInChunk(final Holder<PlacedFeature> feature) {
      InclusiveRange<Integer> domain = new InclusiveRange<>(0, 0);

      for (PlacementModifier modifier : feature.value().placement()) {
         domain = modifier.modifyXzDomain(domain);
      }

      return domain;
   }

   private Biome(
      final Biome.ClimateSettings climateSettings,
      final EnvironmentAttributeMap attributes,
      final BiomeSpecialEffects specialEffects,
      final BiomeGenerationSettings generationSettings
   ) {
      this.climateSettings = climateSettings;
      this.attributes = attributes;
      this.specialEffects = specialEffects;
      this.generationSettings = generationSettings;
   }

   public boolean hasPrecipitation() {
      return this.climateSettings.hasPrecipitation();
   }

   public Biome.Precipitation getPrecipitationAt(final BlockPos pos, final int seaLevel) {
      if (!this.hasPrecipitation()) {
         return Biome.Precipitation.NONE;
      } else {
         return this.coldEnoughToSnow(pos, seaLevel) ? Biome.Precipitation.SNOW : Biome.Precipitation.RAIN;
      }
   }

   private float getHeightAdjustedTemperature(final BlockPos pos, final int seaLevel) {
      float adjustedTemperature = this.climateSettings.temperatureModifier.modifyTemperature(pos, this.getBaseTemperature());
      int snowLevel = seaLevel + 17;
      if (pos.getY() > snowLevel) {
         float v = TEMPERATURE_NOISE.get(pos.getX() / 8.0F, pos.getZ() / 8.0F) * 8.0F;
         return adjustedTemperature - (v + pos.getY() - snowLevel) * 0.05F / 40.0F;
      } else {
         return adjustedTemperature;
      }
   }

   @Deprecated
   private float getTemperature(final BlockPos pos, final int seaLevel) {
      long key = pos.asLong();
      Long2FloatLinkedOpenHashMap cache = this.temperatureCache.get();
      float cached = cache.get(key);
      if (!Float.isNaN(cached)) {
         return cached;
      }

      float temp = this.getHeightAdjustedTemperature(pos, seaLevel);
      if (cache.size() == 1024) {
         cache.removeFirstFloat();
      }

      cache.put(key, temp);
      return temp;
   }

   public boolean shouldFreeze(final LevelReader level, final BlockPos pos) {
      return this.shouldFreeze(level, pos, true);
   }

   public boolean shouldFreeze(final LevelReader level, final BlockPos pos, final boolean checkNeighbors) {
      if (this.warmEnoughToRain(pos, level.getSeaLevel())) {
         return false;
      }

      if (level.isInsideBuildHeight(pos.getY()) && level.getBrightness(LightLayer.BLOCK, pos) < 10) {
         BlockState blockState = level.getBlockState(pos);
         FluidState fluidState = level.getFluidState(pos);
         if (fluidState.isSourceOfType(Fluids.WATER) && blockState.getBlock() instanceof LiquidBlock) {
            if (!checkNeighbors) {
               return true;
            }

            boolean surroundedByWater = level.isWaterAt(pos.west())
               && level.isWaterAt(pos.east())
               && level.isWaterAt(pos.north())
               && level.isWaterAt(pos.south());
            if (!surroundedByWater) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean coldEnoughToSnow(final BlockPos pos, final int seaLevel) {
      return !this.warmEnoughToRain(pos, seaLevel);
   }

   public boolean warmEnoughToRain(final BlockPos pos, final int seaLevel) {
      return this.getTemperature(pos, seaLevel) >= 0.15F;
   }

   public boolean shouldMeltFrozenOceanIcebergSlightly(final BlockPos pos, final int seaLevel) {
      return this.getTemperature(pos, seaLevel) > 0.1F;
   }

   public boolean shouldSnow(final LevelReader level, final BlockPos pos) {
      if (this.getPrecipitationAt(pos, level.getSeaLevel()) != Biome.Precipitation.SNOW) {
         return false;
      }

      if (level.isInsideBuildHeight(pos.getY()) && level.getBrightness(LightLayer.BLOCK, pos) < 10) {
         BlockState state = level.getBlockState(pos);
         if ((state.isAir() || state.is(Blocks.SNOW)) && Blocks.SNOW.defaultBlockState().canSurvive(level, pos)) {
            return true;
         }
      }

      return false;
   }

   public BiomeGenerationSettings getGenerationSettings() {
      return this.generationSettings;
   }

   public float getBaseTemperature() {
      return this.climateSettings.temperature;
   }

   public EnvironmentAttributeMap getAttributes() {
      return this.attributes;
   }

   public BiomeSpecialEffects getSpecialEffects() {
      return this.specialEffects;
   }

   public int getWaterColor() {
      return this.specialEffects.waterColor();
   }

   public static class BiomeBuilder {
      private boolean hasPrecipitation = true;
      private @Nullable Float temperature;
      private Biome.TemperatureModifier temperatureModifier = Biome.TemperatureModifier.NONE;
      private @Nullable Float downfall;
      private final EnvironmentAttributeMap.Builder attributes = EnvironmentAttributeMap.builder();
      private @Nullable BiomeSpecialEffects specialEffects;
      private @Nullable BiomeGenerationSettings generationSettings;

      public Biome.BiomeBuilder hasPrecipitation(final boolean hasPrecipitation) {
         this.hasPrecipitation = hasPrecipitation;
         return this;
      }

      public Biome.BiomeBuilder temperature(final float temperature) {
         this.temperature = temperature;
         return this;
      }

      public Biome.BiomeBuilder downfall(final float downfall) {
         this.downfall = downfall;
         return this;
      }

      public Biome.BiomeBuilder putAttributes(final EnvironmentAttributeMap attributes) {
         this.attributes.putAll(attributes);
         return this;
      }

      public Biome.BiomeBuilder putAttributes(final EnvironmentAttributeMap.Builder attributes) {
         return this.putAttributes(attributes.build());
      }

      public Biome.BiomeBuilder specialEffects(final BiomeSpecialEffects specialEffects) {
         this.specialEffects = specialEffects;
         return this;
      }

      public Biome.BiomeBuilder generationSettings(final BiomeGenerationSettings generationSettings) {
         this.generationSettings = generationSettings;
         return this;
      }

      public Biome.BiomeBuilder temperatureAdjustment(final Biome.TemperatureModifier temperatureModifier) {
         this.temperatureModifier = temperatureModifier;
         return this;
      }

      public Biome build() {
         if (this.temperature != null && this.downfall != null && this.specialEffects != null && this.generationSettings != null) {
            return new Biome(
               new Biome.ClimateSettings(this.hasPrecipitation, this.temperature, this.temperatureModifier, this.downfall),
               this.attributes.build(),
               this.specialEffects,
               this.generationSettings
            );
         } else {
            throw new IllegalStateException("You are missing parameters to build a proper biome\n" + this);
         }
      }

      @Override
      public String toString() {
         return "BiomeBuilder{\nhasPrecipitation="
            + this.hasPrecipitation
            + ",\ntemperature="
            + this.temperature
            + ",\ntemperatureModifier="
            + this.temperatureModifier
            + ",\ndownfall="
            + this.downfall
            + ",\nspecialEffects="
            + this.specialEffects
            + ",\ngenerationSettings="
            + this.generationSettings
            + ",\n}";
      }
   }

   private record ClimateSettings(boolean hasPrecipitation, float temperature, Biome.TemperatureModifier temperatureModifier, float downfall) {
      public static final MapCodec<Biome.ClimateSettings> CODEC = RecordCodecBuilder.mapCodec(
         i -> i.group(
               Codec.BOOL.fieldOf("has_precipitation").forGetter(b -> b.hasPrecipitation),
               Codec.FLOAT.fieldOf("temperature").forGetter(b -> b.temperature),
               Biome.TemperatureModifier.CODEC.optionalFieldOf("temperature_modifier", Biome.TemperatureModifier.NONE).forGetter(b -> b.temperatureModifier),
               Codec.FLOAT.fieldOf("downfall").forGetter(b -> b.downfall)
            )
            .apply(i, Biome.ClimateSettings::new)
      );
   }

   public enum Precipitation implements StringRepresentable {
      NONE("none"),
      RAIN("rain"),
      SNOW("snow");

      public static final Codec<Biome.Precipitation> CODEC = StringRepresentable.fromEnum(Biome.Precipitation::values);
      private final String name;

      Precipitation(final String name) {
         this.name = name;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }

   public enum TemperatureModifier implements StringRepresentable {
      NONE("none") {
         @Override
         public float modifyTemperature(final BlockPos pos, final float baseTemperature) {
            return baseTemperature;
         }
      },
      FROZEN("frozen") {
         @Override
         public float modifyTemperature(final BlockPos pos, final float baseTemperature) {
            double groundValueLargeVariation = Biome.FROZEN_TEMPERATURE_NOISE.get(pos.getX() * 0.05, pos.getZ() * 0.05) * 7.0F;
            double groundValueEdgeVariation = Biome.BIOME_INFO_NOISE.get(pos.getX() * 0.2, pos.getZ() * 0.2);
            double icePatches = groundValueLargeVariation + groundValueEdgeVariation;
            if (icePatches < 0.3) {
               double groundValueSmallVariation = Biome.BIOME_INFO_NOISE.get(pos.getX() * 0.09, pos.getZ() * 0.09);
               if (groundValueSmallVariation < 0.8) {
                  return 0.2F;
               }
            }

            return baseTemperature;
         }
      };

      private final String name;
      public static final Codec<Biome.TemperatureModifier> CODEC = StringRepresentable.fromEnum(Biome.TemperatureModifier::values);

      public abstract float modifyTemperature(final BlockPos pos, final float baseTemperature);

      TemperatureModifier(final String name) {
         this.name = name;
      }

      public String getName() {
         return this.name;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
