// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools.alias;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.structure.pools.StructureTemplatePool;

@FunctionalInterface
public interface PoolAliasLookup {
   PoolAliasLookup EMPTY = key -> key;

   ResourceKey<StructureTemplatePool> lookup(final ResourceKey<StructureTemplatePool> alias);

   static PoolAliasLookup create(final List<PoolAliasBinding> poolAliasBindings, final BlockPos pos, final long seed) {
      if (poolAliasBindings.isEmpty()) {
         return EMPTY;
      }

      RandomSource random = RandomSource.create(seed).forkPositional().at(pos);
      Builder<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> builder = ImmutableMap.builder();
      poolAliasBindings.forEach(binding -> binding.forEachResolved(random, builder::put));
      Map<ResourceKey<StructureTemplatePool>, ResourceKey<StructureTemplatePool>> aliasMappings = builder.build();
      return resourceKey -> Objects.requireNonNull(
         aliasMappings.getOrDefault(resourceKey, resourceKey), () -> "alias " + resourceKey.identifier() + " was mapped to null value"
      );
   }
}
