// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.structures.DesertPyramidStructure (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.structures;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.fastutil.objects.ObjectArrayList;
import com.futureold.worldgen.fastutil.objects.ObjectListIterator;
import java.util.Set;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.SortedArraySet;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.StructureManager;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.entity.BlockEntityTypes;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.SinglePieceStructure;
import com.futureold.worldgen.world.level.levelgen.structure.Structure;
import com.futureold.worldgen.world.level.levelgen.structure.StructurePiece;
import com.futureold.worldgen.world.level.levelgen.structure.StructureType;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.PiecesContainer;
import com.futureold.worldgen.world.level.storage.loot.BuiltInLootTables;

public class DesertPyramidStructure extends SinglePieceStructure {
   public static final MapCodec<DesertPyramidStructure> CODEC = simpleCodec(DesertPyramidStructure::new);

   public DesertPyramidStructure(final Structure.StructureSettings settings) {
      super(DesertPyramidPiece::new, 21, 21, settings);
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
      Set<BlockPos> uniqueSandPlacements = SortedArraySet.create(Vec3i::compareTo);

      for (StructurePiece piece : pieces.pieces()) {
         if (piece instanceof DesertPyramidPiece desertPyramidPiece) {
            uniqueSandPlacements.addAll(desertPyramidPiece.getPotentialSuspiciousSandWorldPositions());
            placeSuspiciousSand(chunkBB, level, desertPyramidPiece.getRandomCollapsedRoofPos());
         }
      }

      ObjectArrayList<BlockPos> shuffledSandPlacements = new ObjectArrayList(uniqueSandPlacements.stream().toList());
      RandomSource positionalRandom = RandomSource.createThreadLocalInstance(level.getSeed()).forkPositional().at(pieces.calculateBoundingBox().getCenter());
      Util.shuffle(shuffledSandPlacements, positionalRandom);
      int suspiciousSandToPlace = Math.min(uniqueSandPlacements.size(), positionalRandom.nextInt(5, 8));
      ObjectListIterator var12 = shuffledSandPlacements.iterator();

      while (var12.hasNext()) {
         BlockPos blockPos = (BlockPos)var12.next();
         if (suspiciousSandToPlace > 0) {
            suspiciousSandToPlace--;
            placeSuspiciousSand(chunkBB, level, blockPos);
         } else if (chunkBB.isInside(blockPos)) {
            level.setBlock(blockPos, Blocks.SAND.defaultBlockState(), 2);
         }
      }
   }

   private static void placeSuspiciousSand(final BoundingBox chunkBB, final WorldGenLevel level, final BlockPos blockPos) {
      if (chunkBB.isInside(blockPos)) {
         level.setBlock(blockPos, Blocks.SUSPICIOUS_SAND.defaultBlockState(), 2);
         level.getBlockEntity(blockPos, BlockEntityTypes.BRUSHABLE_BLOCK)
            .ifPresent(entity -> entity.setLootTable(BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY, blockPos.asLong()));
      }
   }

   @Override
   public StructureType<?> type() {
      return StructureType.DESERT_PYRAMID;
   }
}
