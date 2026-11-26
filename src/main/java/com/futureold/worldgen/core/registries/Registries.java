package com.futureold.worldgen.core.registries;

import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.world.level.biome.Biome;
import com.futureold.worldgen.world.level.biome.BiomeSource;
import com.futureold.worldgen.world.level.biome.MultiNoiseBiomeSourceParameterList;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.levelgen.NoiseGeneratorSettings;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunction;
import com.futureold.worldgen.world.level.levelgen.material.condition.MaterialCondition;
import com.futureold.worldgen.world.level.levelgen.material.rule.MaterialRule;
import com.futureold.worldgen.world.level.levelgen.synth.NormalNoise;

/**
 * Shim of 26.3's {@code Registries}: the keys of the registries the ported classes name. A line of 26.3's
 * Registries.java is added here as it is when a ported class needs its registry.
 */
public final class Registries {

    public static final Identifier ROOT_REGISTRY_NAME = Identifier.withDefaultNamespace("root");
    public static final ResourceKey<Registry<Block>> BLOCK = createRegistryKey("block");
    public static final ResourceKey<Registry<MapCodec<? extends DensityFunction>>> DENSITY_FUNCTION_TYPE = createRegistryKey("worldgen/density_function_type");
    public static final ResourceKey<Registry<MapCodec<? extends MaterialCondition>>> MATERIAL_CONDITION_TYPE = createRegistryKey(
        "worldgen/material_condition_type"
    );
    public static final ResourceKey<Registry<MapCodec<? extends MaterialRule>>> MATERIAL_RULE_TYPE = createRegistryKey("worldgen/material_rule_type");
    public static final ResourceKey<Registry<Biome>> BIOME = createRegistryKey("worldgen/biome");
    public static final ResourceKey<Registry<DensityFunction>> DENSITY_FUNCTION = createRegistryKey("worldgen/density_function");
    public static final ResourceKey<Registry<MaterialCondition>> MATERIAL_CONDITION = createRegistryKey("worldgen/material_condition");
    public static final ResourceKey<Registry<MaterialRule>> MATERIAL_RULE = createRegistryKey("worldgen/material_rule");
    public static final ResourceKey<Registry<NoiseGeneratorSettings>> NOISE_SETTINGS = createRegistryKey("worldgen/noise_settings");
    public static final ResourceKey<Registry<NormalNoise>> NOISE = createRegistryKey("worldgen/noise");
    public static final ResourceKey<Registry<MultiNoiseBiomeSourceParameterList>> MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST = createRegistryKey(
        "worldgen/multi_noise_biome_source_parameter_list"
    );
    public static final ResourceKey<Registry<MapCodec<? extends BiomeSource>>> BIOME_SOURCE = createRegistryKey("worldgen/biome_source");

    private Registries() {}

    private static <T> ResourceKey<Registry<T>> createRegistryKey(final String name) {
        return ResourceKey.createRegistryKey(Identifier.withDefaultNamespace(name));
    }
}
