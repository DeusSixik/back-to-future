// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.structures.ShipwreckStructure (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.structures;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.levelgen.structure.BoundingBox;
import com.futureold.worldgen.world.level.levelgen.structure.Structure;
import com.futureold.worldgen.world.level.levelgen.structure.StructureType;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class ShipwreckStructure extends Structure {
   public static final MapCodec<ShipwreckStructure> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(settingsCodec(i), Codec.BOOL.fieldOf("is_beached").forGetter(s -> s.isBeached)).apply(i, ShipwreckStructure::new)
   );
   public final boolean isBeached;

   public ShipwreckStructure(final Structure.StructureSettings settings, final boolean isBeached) {
      super(settings);
      this.isBeached = isBeached;
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(final Structure.GenerationContext context) {
      Heightmap.Types type = this.isBeached ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG;
      return onTopOfChunkCenter(context, type, builder -> this.generatePieces(builder, context));
   }

   private void generatePieces(final StructurePiecesBuilder builder, final Structure.GenerationContext context) {
      Rotation rotation = Rotation.getRandom(context.random());
      BlockPos offset = new BlockPos(context.chunkPos().getMinBlockX(), 90, context.chunkPos().getMinBlockZ());
      ShipwreckPieces.ShipwreckPiece piece = ShipwreckPieces.addRandomPiece(
         com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager.INSTANCE /* futureold: the mod's templates */, offset, rotation, builder, context.random(), this.isBeached
      );
      if (piece.isTooBigToFitInWorldGenRegion()) {
         BoundingBox bb = piece.getBoundingBox();
         int height;
         if (this.isBeached) {
            int minY = Structure.getLowestY(context, bb.minX(), bb.getXSpan(), bb.minZ(), bb.getZSpan());
            height = piece.calculateBeachedPosition(minY, context.random());
         } else {
            height = Structure.getMeanFirstOccupiedHeight(context, bb.minX(), bb.getXSpan(), bb.minZ(), bb.getZSpan());
         }

         piece.adjustPositionHeight(height);
      }
   }

   @Override
   public StructureType<?> type() {
      return StructureType.SHIPWRECK;
   }
}
