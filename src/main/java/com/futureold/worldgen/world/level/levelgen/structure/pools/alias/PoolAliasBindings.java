// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasBindings (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pools.alias;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;

public class PoolAliasBindings {
   public static MapCodec<? extends PoolAliasBinding> bootstrap(final Registry<MapCodec<? extends PoolAliasBinding>> registry) {
      Registry.register(registry, "random", RandomPoolAlias.CODEC);
      Registry.register(registry, "random_group", RandomGroupPoolAlias.CODEC);
      return Registry.register(registry, "direct", DirectPoolAlias.CODEC);
   }
}
