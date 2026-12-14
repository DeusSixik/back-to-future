// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ServerLevelAccessor;
import com.futureold.worldgen.annotations.Nullable;

public interface StructureProcessor {
   default StructureTemplate.@Nullable StructureBlockInfo processBlock(
      final LevelReader level,
      final BlockPos targetPosition,
      final BlockPos referencePos,
      final BlockPos templateRelativePos,
      final StructureTemplate.StructureBlockInfo processedBlockInfo,
      final StructurePlaceSettings settings
   ) {
      return processedBlockInfo;
   }

   MapCodec<? extends StructureProcessor> codec();

   default List<StructureTemplate.StructureBlockInfo> finalizeProcessing(
      final ServerLevelAccessor level,
      final BlockPos position,
      final BlockPos referencePos,
      final List<StructureTemplate.StructureBlockInfo> originalBlockInfoList,
      final List<StructureTemplate.StructureBlockInfo> processedBlockInfoList,
      final StructurePlaceSettings settings
   ) {
      return processedBlockInfoList;
   }

   default boolean evaluatesEntirePieceState() {
      return false;
   }
}
