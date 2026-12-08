package com.futureold.worldgen.data.worldgen;

import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.world.level.levelgen.structure.pools.StructureTemplatePool;

/**
 * Shim of 26.3's {@code Pools} (data generation): the keys of template pools. The pools are 26.3's data files
 * (platform/WorldgenRegistries).
 */
public final class Pools {

    public static final ResourceKey<StructureTemplatePool> EMPTY = createKey("empty");

    private Pools() {}

    public static ResourceKey<StructureTemplatePool> createKey(final Identifier location) {
        return ResourceKey.create(Registries.TEMPLATE_POOL, location);
    }

    public static ResourceKey<StructureTemplatePool> createKey(final String name) {
        return createKey(Identifier.withDefaultNamespace(name));
    }

    public static ResourceKey<StructureTemplatePool> parseKey(final String name) {
        return createKey(Identifier.parse(name));
    }
}
