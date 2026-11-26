package com.futureold.worldgen.core.registries;

import java.util.ArrayList;
import java.util.List;

import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.world.level.biome.BiomeSource;
import com.futureold.worldgen.world.level.biome.BiomeSources;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunction;
import com.futureold.worldgen.world.level.levelgen.densityfunction.DensityFunctions;
import com.futureold.worldgen.world.level.levelgen.material.MaterialRules;
import com.futureold.worldgen.world.level.levelgen.material.condition.MaterialCondition;
import com.futureold.worldgen.world.level.levelgen.material.rule.MaterialRule;

/**
 * Shim of 26.3's {@code BuiltInRegistries}: the registries filled by code that the ported classes name, filled by the
 * same bootstrap methods as in 26.3 (a line of 26.3's BuiltInRegistries.java is added here as it is). Blocks are any
 * 26.3 block id ({@link Block#byName}).
 */
public final class BuiltInRegistries {

    private static final List<Runnable> LOADERS = new ArrayList<>();
    public static final Registry<Block> BLOCK = new Registry<>(Registries.BLOCK, Block::byName);
    public static final Registry<MapCodec<? extends MaterialCondition>> MATERIAL_CONDITION_TYPE = registerSimple(
        Registries.MATERIAL_CONDITION_TYPE, MaterialRules::bootstrapConditions
    );
    public static final Registry<MapCodec<? extends MaterialRule>> MATERIAL_RULE_TYPE = registerSimple(
        Registries.MATERIAL_RULE_TYPE, MaterialRules::bootstrapRules
    );
    public static final Registry<MapCodec<? extends DensityFunction>> DENSITY_FUNCTION_TYPE = registerSimple(
        Registries.DENSITY_FUNCTION_TYPE, DensityFunctions::bootstrap
    );

    public static final Registry<MapCodec<? extends BiomeSource>> BIOME_SOURCE = registerSimple(Registries.BIOME_SOURCE, BiomeSources::bootstrap);

    static {
        // as 26.3's Bootstrap: the registries are filled once all of them exist (their entries' classes name them)
        LOADERS.forEach(Runnable::run);
    }

    private BuiltInRegistries() {}

    /** As 26.3's Bootstrap.bootStrap: the built-in registries first, before any class whose codec names them. */
    public static void bootstrap() {}

    private static <T> Registry<T> registerSimple(final ResourceKey<? extends Registry<T>> name, final RegistryBootstrap<T> loader) {
        Registry<T> registry = new Registry<>(name, null);
        LOADERS.add(() -> loader.run(registry));
        return registry;
    }

    @FunctionalInterface
    interface RegistryBootstrap<T> {

        Object run(Registry<T> registry);
    }
}
