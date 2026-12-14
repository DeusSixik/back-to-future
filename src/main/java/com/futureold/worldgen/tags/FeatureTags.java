// Ported from Minecraft 26.4: net.minecraft.tags.FeatureTags (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.tags;

import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.world.level.levelgen.feature.Feature;

public class FeatureTags {
   public static final TagKey<Feature> CAN_SPAWN_FROM_BONE_MEAL = create("can_spawn_from_bone_meal");

   private FeatureTags() {
   }

   private static TagKey<Feature> create(final String name) {
      return TagKey.create(Registries.FEATURE, Identifier.withDefaultNamespace(name));
   }
}
