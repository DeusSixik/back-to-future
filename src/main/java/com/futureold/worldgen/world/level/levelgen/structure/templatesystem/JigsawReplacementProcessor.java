// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.templatesystem;

import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.SharedConstants;
import com.futureold.worldgen.commands.arguments.blocks.BlockStateParser;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.logging.Logger;

public class JigsawReplacementProcessor implements StructureProcessor {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<JigsawReplacementProcessor> MAP_CODEC = MapCodec.unit(() -> JigsawReplacementProcessor.INSTANCE);
   public static final JigsawReplacementProcessor INSTANCE = new JigsawReplacementProcessor();

   private JigsawReplacementProcessor() {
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
      BlockState state = processedBlockInfo.state();
      if (!state.is(Blocks.JIGSAW) || SharedConstants.DEBUG_KEEP_JIGSAW_BLOCKS_DURING_STRUCTURE_GEN) {
         return processedBlockInfo;
      }

      if (processedBlockInfo.nbt() == null) {
         LOGGER.warn("Jigsaw block at {} is missing nbt, will not replace", targetPosition);
         return processedBlockInfo;
      }

      String stateString = processedBlockInfo.nbt().getStringOr("final_state", "minecraft:air");

      BlockState blockState;
      try {
         BlockStateParser.BlockResult result = BlockStateParser.parseForBlock(com.futureold.worldgen.core.registries.BuiltInRegistries.BLOCK, stateString, true) /* futureold */;
         blockState = result.blockState();
      } catch (IllegalArgumentException e) /* futureold: the parser shim */ {
         LOGGER.error("Failed to parse jigsaw replacement state '{}' at {}: {}", new Object[]{stateString, targetPosition, e.getMessage()});
         return null;
      }

      return blockState.is(Blocks.STRUCTURE_VOID) ? null : new StructureTemplate.StructureBlockInfo(processedBlockInfo.pos(), blockState, null);
   }

   @Override
   public MapCodec<JigsawReplacementProcessor> codec() {
      return MAP_CODEC;
   }
}
