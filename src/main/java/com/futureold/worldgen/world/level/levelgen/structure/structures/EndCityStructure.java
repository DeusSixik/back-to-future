// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.structures.EndCityStructure (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.structures;

import com.google.common.collect.Lists;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.levelgen.structure.Structure;
import com.futureold.worldgen.world.level.levelgen.structure.StructurePiece;
import com.futureold.worldgen.world.level.levelgen.structure.StructureType;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class EndCityStructure extends Structure {
   public static final MapCodec<EndCityStructure> CODEC = simpleCodec(EndCityStructure::new);
   private static final int START_OFFSET_IN_CHUNK = 7;

   public EndCityStructure(final Structure.StructureSettings settings) {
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
         : Optional.of(new Structure.GenerationStub(startPos, builder -> this.generatePieces(builder, startPos, rotation, context)));
   }

   private void generatePieces(
      final StructurePiecesBuilder builder, final BlockPos startPos, final Rotation rotation, final Structure.GenerationContext context
   ) {
      List<StructurePiece> pieces = Lists.newArrayList();
      EndCityPieces.startHouseTower(com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager.INSTANCE /* futureold: the mod's templates */, startPos, rotation, pieces, context.random());
      pieces.forEach(builder::addPiece);
   }

   @Override
   public StructureType<?> type() {
      return StructureType.END_CITY;
   }
}
