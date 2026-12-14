// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.placement.StructurePlacements (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.Registry;
import com.futureold.worldgen.core.WritableRegistry;

public interface StructurePlacements {
   static void bootstrap(final WritableRegistry<MapCodec<? extends StructurePlacement>> registry) {
      Registry.register(registry, "concentric_rings", ConcentricRingsStructurePlacement.CODEC);
      Registry.register(registry, "dimension_origin", DimensionOriginStructurePlacement.CODEC);
      Registry.register(registry, "random_spread", RandomSpreadStructurePlacement.CODEC);
   }
}
