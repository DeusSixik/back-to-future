// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionStructure (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.StructureManager;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.Structure;
import com.futureold.worldgen.world.level.levelgen.structure.StructureType;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.PiecesContainer;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class WoodlandMansionStructure extends Structure {
   public static final MapCodec<WoodlandMansionStructure> CODEC = simpleCodec(WoodlandMansionStructure::new);
   private static final int START_OFFSET_IN_CHUNK = 7;

   public WoodlandMansionStructure(final Structure.StructureSettings settings) {
      super(settings);
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(final Structure.GenerationContext context) {
      ChunkPos chunkPos = context.chunkPos();
      int blockX = chunkPos.getBlockX(7);
      int blockZ = chunkPos.getBlockZ(7);
      if (!context.couldValidBiomeExistInTerrainColumn(blockX, blockZ)) {
         return Optional.empty();
      }

      Rotation rotation = Rotation.getRandom(context.random());
      BlockPos startPos = this.getLowestYIn5by5Box(context, blockX, blockZ, rotation);
      return startPos.getY() < 60
         ? Optional.empty()
         : Optional.of(new Structure.GenerationStub(startPos, builder -> this.generatePieces(builder, context, startPos, rotation)));
   }

   private void generatePieces(
      final StructurePiecesBuilder builder, final Structure.GenerationContext context, final BlockPos startPos, final Rotation rotation
   ) {
      List<WoodlandMansionPieces.WoodlandMansionPiece> wmPieces = Lists.newLinkedList();
      WoodlandMansionPieces.generateMansion(com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager.INSTANCE /* futureold: the mod's templates */, startPos, rotation, wmPieces, context.random());
      wmPieces.forEach(builder::addPiece);
   }

   @Override
   public void afterPlace(
      final WorldGenLevel level,
      final StructureManager structureManager,
      final ChunkGenerator generator,
      final RandomSource random,
      final BoundingBox chunkBB,
      final ChunkPos chunkPos,
      final PiecesContainer pieces
   ) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      int minY = level.getMinY();
      BoundingBox boundingBox = pieces.calculateBoundingBox();
      int yStart = boundingBox.minY();

      for (int x = chunkBB.minX(); x <= chunkBB.maxX(); x++) {
         for (int z = chunkBB.minZ(); z <= chunkBB.maxZ(); z++) {
            pos.set(x, yStart, z);
            if (!level.isEmptyBlock(pos) && boundingBox.isInside(pos) && pieces.isInsidePiece(pos)) {
               for (int y = yStart - 1; y > minY; y--) {
                  pos.setY(y);
                  if (!level.isEmptyBlock(pos) && !level.getBlockState(pos).liquid()) {
                     break;
                  }

                  level.setBlock(pos, Blocks.COBBLESTONE.defaultBlockState(), 2);
               }
            }
         }
      }
   }

   @Override
   public StructureType<?> type() {
      return StructureType.WOODLAND_MANSION;
   }
}
