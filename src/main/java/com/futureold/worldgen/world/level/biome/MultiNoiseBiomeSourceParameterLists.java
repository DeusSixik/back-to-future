// Ported from Minecraft 26.3: net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.biome;

import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;

public class MultiNoiseBiomeSourceParameterLists {
   public static final ResourceKey<MultiNoiseBiomeSourceParameterList> NETHER = register("nether");
   public static final ResourceKey<MultiNoiseBiomeSourceParameterList> OVERWORLD = register("overworld");

   private static ResourceKey<MultiNoiseBiomeSourceParameterList> register(final String name) {
      return ResourceKey.create(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, Identifier.withDefaultNamespace(name));
   }
}
