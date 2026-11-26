package com.futureold.worldgen.world.level.biome;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.util.StringRepresentable;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.levelgen.LegacyRandomSource;
import com.futureold.worldgen.world.level.levelgen.WorldgenRandom;
import com.futureold.worldgen.world.level.levelgen.synth.Noise;
import com.futureold.worldgen.world.level.levelgen.synth.NoiseStack;
import com.futureold.worldgen.world.level.levelgen.synth.SimplexNoise;

/**
 * Temporary shim of 26.3's {@code Biome} until the biome stage ports it whole (with its attributes, effects,
 * features and mobs): its climate only, the methods copied from 26.3 as they are (without the temperature cache, which
 * only saves time).
 */
public final class Biome {

    public static final Codec<Biome> DIRECT_CODEC = RecordCodecBuilder.create(
        i -> i.group(Biome.ClimateSettings.CODEC.forGetter(b -> b.climateSettings)).apply(i, Biome::new)
    );
    public static final Codec<Holder<Biome>> CODEC = RegistryCodecs.holder(Registries.BIOME, DIRECT_CODEC);
    public static final Codec<HolderSet<Biome>> LIST_CODEC = RegistryCodecs.holderSet(Registries.BIOME, DIRECT_CODEC);
    private static final Noise TEMPERATURE_NOISE = new SimplexNoise(new WorldgenRandom(new LegacyRandomSource(1234L)), true);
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
    @Deprecated
    public static final Noise BIOME_INFO_NOISE = new SimplexNoise(new WorldgenRandom(new LegacyRandomSource(2345L)), true);
    private final Biome.ClimateSettings climateSettings;

    Biome(final Biome.ClimateSettings climateSettings) {
        this.climateSettings = climateSettings;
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

    private float getTemperature(final BlockPos pos, final int seaLevel) {
        return this.getHeightAdjustedTemperature(pos, seaLevel);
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

    public float getBaseTemperature() {
        return this.climateSettings.temperature;
    }

    public float getDownfall() {
        return this.climateSettings.downfall;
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
