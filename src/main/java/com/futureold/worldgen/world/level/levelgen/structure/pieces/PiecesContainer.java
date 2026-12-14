// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.pieces;

import com.google.common.collect.ImmutableMap;
import com.futureold.worldgen.logging.LogUtils;
import java.util.List;
import java.util.Map;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.resources.Identifier;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.StructurePiece;
import com.futureold.worldgen.logging.Logger;

public record PiecesContainer(List<StructurePiece> pieces) {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Identifier JIGSAW_RENAME = Identifier.withDefaultNamespace("jigsaw");
   private static final Map<Identifier, Identifier> RENAMES = ImmutableMap.<Identifier, Identifier>builder() /* futureold: typed */
      .put(Identifier.withDefaultNamespace("nvi"), JIGSAW_RENAME)
      .put(Identifier.withDefaultNamespace("pcp"), JIGSAW_RENAME)
      .put(Identifier.withDefaultNamespace("bastionremnant"), JIGSAW_RENAME)
      .put(Identifier.withDefaultNamespace("runtime"), JIGSAW_RENAME)
      .build();

   public PiecesContainer(final List<StructurePiece> pieces) {
      if (pieces.isEmpty()) {
         throw new IllegalArgumentException("PiecesContainer requires at least one piece");
      }

      this.pieces = List.copyOf(pieces);
   }

   public boolean isInsidePiece(final BlockPos startPos) {
      for (StructurePiece piece : this.pieces) {
         if (piece.getBoundingBox().isInside(startPos)) {
            return true;
         }
      }

      return false;
   }

   public BoundingBox calculateBoundingBox() {
      return StructurePiece.createBoundingBox(this.pieces.stream());
   }
}
