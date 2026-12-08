// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.TemplateStructurePiece (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure;

import com.futureold.worldgen.logging.LogUtils;
import com.futureold.worldgen.commands.arguments.blocks.BlockStateParser;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.ServerLevelAccessor;
import com.futureold.worldgen.world.level.StructureManager;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.StructureMode;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.StructurePieceType;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import com.futureold.worldgen.logging.Logger;

public abstract class TemplateStructurePiece extends StructurePiece {
   private static final Logger LOGGER = LogUtils.getLogger();
   protected final String templateName;
   protected final StructureTemplate template;
   protected final StructurePlaceSettings placeSettings;
   protected BlockPos templatePosition;

   public TemplateStructurePiece(
      final StructurePieceType type,
      final int genDepth,
      final StructureTemplateManager structureTemplateManager,
      final Identifier templateLocation,
      final String templateName,
      final StructurePlaceSettings placeSettings,
      final BlockPos position
   ) {
      super(type, genDepth, structureTemplateManager.getOrCreate(templateLocation).getBoundingBox(placeSettings, position));
      this.setOrientation(Direction.NORTH);
      this.templateName = templateName;
      this.templatePosition = position;
      this.template = structureTemplateManager.getOrCreate(templateLocation);
      this.placeSettings = placeSettings;
   }

   protected Identifier makeTemplateLocation() {
      return Identifier.parse(this.templateName);
   }

   @Override
   public void postProcess(
      final WorldGenLevel level,
      final StructureManager structureManager,
      final ChunkGenerator generator,
      final RandomSource random,
      final BoundingBox chunkBB,
      final ChunkPos chunkPos,
      final BlockPos referencePos
   ) {
      this.placeSettings.setBoundingBox(chunkBB);
      this.boundingBox = this.template.getBoundingBox(this.placeSettings, this.templatePosition);
      if (this.template.placeInWorld(level, this.templatePosition, referencePos, this.placeSettings, random, 2)) {
         for (StructureTemplate.StructureBlockInfo dataMarker : this.template.filterBlocks(this.templatePosition, this.placeSettings, Blocks.STRUCTURE_BLOCK)) {
            if (dataMarker.nbt() != null) {
               StructureMode mode = dataMarker.nbt().<StructureMode>read("mode", StructureMode.LEGACY_CODEC).orElseThrow();
               if (mode == StructureMode.DATA) {
                  this.handleDataMarker(dataMarker.nbt().getStringOr("metadata", ""), dataMarker.pos(), level, random, chunkBB);
               }
            }
         }

         for (StructureTemplate.StructureBlockInfo jigsawBlock : this.template.filterBlocks(this.templatePosition, this.placeSettings, Blocks.JIGSAW)) {
            if (jigsawBlock.nbt() != null) {
               String stateString = jigsawBlock.nbt().getStringOr("final_state", "minecraft:air");
               BlockState targetState = Blocks.AIR.defaultBlockState();

               try {
                  targetState = BlockStateParser.parseForBlock(com.futureold.worldgen.core.registries.BuiltInRegistries.BLOCK, stateString, true) /* futureold */.blockState();
               } catch (IllegalArgumentException e) /* futureold: the parser shim */ {
                  LOGGER.error("Error while parsing blockstate {} in jigsaw block @ {}", stateString, jigsawBlock.pos());
               }

               level.setBlockAndUpdate(jigsawBlock.pos(), targetState);
            }
         }
      }
   }

   protected abstract void handleDataMarker(String markerId, BlockPos position, ServerLevelAccessor level, RandomSource random, BoundingBox chunkBB);

   @Deprecated
   @Override
   public void move(final int dx, final int dy, final int dz) {
      super.move(dx, dy, dz);
      this.templatePosition = this.templatePosition.offset(dx, dy, dz);
   }

   @Override
   public Rotation getRotation() {
      return this.placeSettings.getRotation();
   }

   public StructureTemplate template() {
      return this.template;
   }

   public BlockPos templatePosition() {
      return this.templatePosition;
   }

   public StructurePlaceSettings placeSettings() {
      return this.placeSettings;
   }
}
