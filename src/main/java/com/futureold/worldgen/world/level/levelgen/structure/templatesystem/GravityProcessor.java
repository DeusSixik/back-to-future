// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.templatesystem.GravityProcessor (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.annotations.Nullable;

public class GravityProcessor implements StructureProcessor {
   public static final MapCodec<GravityProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Heightmap.Types.CODEC.optionalFieldOf("heightmap", Heightmap.Types.WORLD_SURFACE_WG).forGetter(p -> p.heightmap),
            Codec.INT.optionalFieldOf("offset", 0).forGetter(p -> p.offset)
         )
         .apply(i, GravityProcessor::new)
   );
   private final Heightmap.Types heightmap;
   private final int offset;

   public GravityProcessor(final Heightmap.Types heightmap, final int offset) {
      this.heightmap = heightmap;
      this.offset = offset;
   }

   @Override
   public StructureTemplate.@Nullable StructureBlockInfo processBlock(
      final LevelReader level,
      final BlockPos targetPosition,
      final BlockPos referencePos,
      final BlockPos templateRelativePos,
      final StructureTemplate.StructureBlockInfo processedBlockInfo,
      final StructurePlaceSettings settings
   ) {
      Heightmap.Types heightmap;{
         heightmap = this.heightmap;
      }

      BlockPos pos = processedBlockInfo.pos();
      int height = level.getHeight(heightmap, pos.getX(), pos.getZ()) + this.offset;
      int delta = templateRelativePos.getY();
      return new StructureTemplate.StructureBlockInfo(
         new BlockPos(pos.getX(), height + delta, pos.getZ()), processedBlockInfo.state(), processedBlockInfo.nbt()
      );
   }

   @Override
   public MapCodec<GravityProcessor> codec() {
      return MAP_CODEC;
   }
}
