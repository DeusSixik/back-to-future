// Ported from Minecraft 26.4: net.minecraft.data.worldgen.features.FeatureUtils (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.data.worldgen.features;

import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.resources.ResourceKey;
import com.futureold.worldgen.world.level.levelgen.feature.Feature;

public class FeatureUtils {

   public static ResourceKey<Feature> createKey(final String name) {
      return ResourceKey.create(Registries.FEATURE, Identifier.withDefaultNamespace(name));
   }
}
