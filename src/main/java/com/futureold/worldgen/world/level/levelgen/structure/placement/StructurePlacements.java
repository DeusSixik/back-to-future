// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.placement.StructurePlacements (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;

public interface StructurePlacements {
   static MapCodec<? extends StructurePlacement> bootstrap(final Registry<MapCodec<? extends StructurePlacement>> registry) {
      Registry.register(registry, "concentric_rings", ConcentricRingsStructurePlacement.CODEC);
      Registry.register(registry, "dimension_origin", DimensionOriginStructurePlacement.CODEC);
      return Registry.register(registry, "random_spread", RandomSpreadStructurePlacement.CODEC);
   }
}
