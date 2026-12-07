// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.StructureStart (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure;

import com.futureold.worldgen.logging.LogUtils;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.StructureManager;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.PiecesContainer;
import com.futureold.worldgen.annotations.Nullable;
import com.futureold.worldgen.logging.Logger;

public final class StructureStart {
   public static final String INVALID_START_ID = "INVALID";
   public static final StructureStart INVALID_START = new StructureStart(null, new ChunkPos(0, 0), 0, new PiecesContainer(List.of()));
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Structure structure;
   private final PiecesContainer pieceContainer;
   private final ChunkPos chunkPos;
   private int references;
   private volatile @Nullable BoundingBox cachedBoundingBox;

   public StructureStart(final Structure structure, final ChunkPos chunkPos, final int references, final PiecesContainer pieceContainer) {
      this.structure = structure;
      this.chunkPos = chunkPos;
      this.references = references;
      this.pieceContainer = pieceContainer;
   }

   public BoundingBox getBoundingBox() {
      BoundingBox boundingBox = this.cachedBoundingBox;
      if (boundingBox == null) {
         boundingBox = this.structure.adjustBoundingBox(this.pieceContainer.calculateBoundingBox());
         this.cachedBoundingBox = boundingBox;
      }

      return boundingBox;
   }

   public void placeInChunk(
      final WorldGenLevel level,
      final StructureManager structureManager,
      final ChunkGenerator generator,
      final RandomSource random,
      final BoundingBox chunkBB,
      final ChunkPos chunkPos
   ) {
      List<StructurePiece> pieces = this.pieceContainer.pieces();
      if (!pieces.isEmpty()) {
         BoundingBox centerBB = pieces.get(0).boundingBox;
         BlockPos centerPos = centerBB.getCenter();
         BlockPos referencePos = new BlockPos(centerPos.getX(), centerBB.minY(), centerPos.getZ());

         for (StructurePiece next : pieces) {
            if (next.getBoundingBox().intersects(chunkBB)) {
               next.postProcess(level, structureManager, generator, random, chunkBB, chunkPos, referencePos);
            }
         }

         this.structure.afterPlace(level, structureManager, generator, random, chunkBB, chunkPos, this.pieceContainer);
      }
   }

   public boolean isValid() {
      return !this.pieceContainer.isEmpty();
   }

   public ChunkPos getChunkPos() {
      return this.chunkPos;
   }

   public boolean canBeReferenced() {
      return this.references < this.getMaxReferences();
   }

   public void addReference() {
      this.references++;
   }

   public int getReferences() {
      return this.references;
   }

   protected int getMaxReferences() {
      return 1;
   }

   public Structure getStructure() {
      return this.structure;
   }

   public List<StructurePiece> getPieces() {
      return this.pieceContainer.pieces();
   }
}
