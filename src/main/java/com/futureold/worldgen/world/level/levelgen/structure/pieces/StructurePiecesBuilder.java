// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pieces;

import java.util.ArrayList;
import java.util.List;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.StructurePiece;
import com.futureold.worldgen.annotations.Nullable;

public class StructurePiecesBuilder {
   private final List<StructurePiece> pieces = new ArrayList<>();

   public void addPiece(final StructurePiece piece) {
      this.pieces.add(piece);
   }

   public @Nullable StructurePiece findCollisionPiece(final BoundingBox box) {
      return StructurePiece.findCollisionPiece(this.pieces, box);
   }

   @Deprecated
   public void offsetPiecesVertically(final int dy) {
      for (StructurePiece piece : this.pieces) {
         piece.move(0, dy, 0);
      }
   }

   @Deprecated
   public int moveBelowSeaLevel(final int seaLevel, final int minY, final RandomSource random, final int offset) {
      int maxY = seaLevel - offset;
      BoundingBox boundingBox = this.getBoundingBox();
      int y1Pos = boundingBox.getYSpan() + minY + 1;
      if (y1Pos < maxY) {
         y1Pos += random.nextInt(maxY - y1Pos);
      }

      int dy = y1Pos - boundingBox.maxY();
      this.offsetPiecesVertically(dy);
      return dy;
   }

   public void moveInsideHeights(final RandomSource random, final int lowestAllowed, final int highestAllowed) {
      BoundingBox boundingBox = this.getBoundingBox();
      int heightSpan = highestAllowed - lowestAllowed + 1 - boundingBox.getYSpan();
      int y0Pos;
      if (heightSpan > 1) {
         y0Pos = lowestAllowed + random.nextInt(heightSpan);
      } else {
         y0Pos = lowestAllowed;
      }

      int dy = y0Pos - boundingBox.minY();
      this.offsetPiecesVertically(dy);
   }

   public @Nullable PiecesContainer build() {
      return this.pieces.isEmpty() ? null : new PiecesContainer(this.pieces) /* futureold: buildOrThrow() */;
   }

   public PiecesContainer buildOrThrow() {
      return new PiecesContainer(this.pieces);
   }

   public void clear() {
      this.pieces.clear();
   }

   public boolean isEmpty() {
      return this.pieces.isEmpty();
   }

   public BoundingBox getBoundingBox() {
      return StructurePiece.createBoundingBox(this.pieces.stream());
   }
}
