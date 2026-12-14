// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.placement.DimensionOriginStructurePlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.chunk.ChunkGeneratorStructureState;

public class DimensionOriginStructurePlacement implements StructurePlacement {
   public static final DimensionOriginStructurePlacement INSTANCE = new DimensionOriginStructurePlacement();
   public static final MapCodec<DimensionOriginStructurePlacement> CODEC = MapCodec.unit(INSTANCE);

   private DimensionOriginStructurePlacement() {
   }

   @Override
   public boolean isStructureChunk(final ChunkGeneratorStructureState state, final int sourceX, final int sourceZ) {
      ChunkPos origin = state.getDimensionOrigin();
      return origin.x() == sourceX && origin.z() == sourceZ;
   }

   @Override
   public MapCodec<DimensionOriginStructurePlacement> codec() {
      return CODEC;
   }
}
