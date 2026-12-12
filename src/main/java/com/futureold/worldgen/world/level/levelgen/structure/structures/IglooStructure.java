// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.structures.IglooStructure (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.structures;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.block.Rotation;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.levelgen.WorldgenRandom;
import com.futureold.worldgen.world.level.levelgen.structure.Structure;
import com.futureold.worldgen.world.level.levelgen.structure.StructureType;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class IglooStructure extends Structure {
   public static final MapCodec<IglooStructure> CODEC = simpleCodec(IglooStructure::new);

   public IglooStructure(final Structure.StructureSettings settings) {
      super(settings);
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(final Structure.GenerationContext context) {
      return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, builder -> this.generatePieces(builder, context));
   }

   private void generatePieces(final StructurePiecesBuilder builder, final Structure.GenerationContext context) {
      ChunkPos chunkPos = context.chunkPos();
      WorldgenRandom random = context.random();
      BlockPos startPos = new BlockPos(chunkPos.getMinBlockX(), 90, chunkPos.getMinBlockZ());
      Rotation rotation = Rotation.getRandom(random);
      IglooPieces.addPieces(com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager.INSTANCE /* futureold: the mod's templates */, startPos, rotation, builder, random);
   }

   @Override
   public StructureType<?> type() {
      return StructureType.IGLOO;
   }
}
