// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.placement.StructurePlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.placement;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.chunk.ChunkGeneratorStructureState;

public interface StructurePlacement {
   Codec<StructurePlacement> CODEC = BuiltInRegistries.STRUCTURE_PLACEMENT.byNameCodec().dispatch(StructurePlacement::codec, c -> c);

   boolean isStructureChunk(ChunkGeneratorStructureState state, int sourceX, int sourceZ);

   default boolean applyAdditionalChunkRestrictions(final int sourceX, final int sourceZ, final long levelSeed) {
      return true;
   }

   default BlockPos getLocatePos(final ChunkPos chunkPos) {
      return new BlockPos(chunkPos.getMinBlockX(), 0, chunkPos.getMinBlockZ()).offset(this.locateOffset());
   }

   default Vec3i locateOffset() {
      return Vec3i.ZERO;
   }

   MapCodec<? extends StructurePlacement> codec();
}
