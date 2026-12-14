// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.structures.NetherFortressStructure (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.structures;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.ChunkPos;
import com.futureold.worldgen.world.level.levelgen.structure.Structure;
import com.futureold.worldgen.world.level.levelgen.structure.StructurePiece;
import com.futureold.worldgen.world.level.levelgen.structure.StructureType;
import com.futureold.worldgen.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class NetherFortressStructure extends Structure {
   public static final MapCodec<NetherFortressStructure> CODEC = simpleCodec(NetherFortressStructure::new);

   public NetherFortressStructure(final Structure.StructureSettings settings) {
      super(settings);
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(final Structure.GenerationContext context) {
      ChunkPos chunkPos = context.chunkPos();
      BlockPos startPos = new BlockPos(chunkPos.getMinBlockX(), 64, chunkPos.getMinBlockZ());
      return Optional.of(new Structure.GenerationStub(startPos, builder -> generatePieces(builder, context)));
   }

   private static void generatePieces(final StructurePiecesBuilder builder, final Structure.GenerationContext context) {
      NetherFortressPieces.StartPiece start = new NetherFortressPieces.StartPiece(
         context.random(), context.chunkPos().getBlockX(2), context.chunkPos().getBlockZ(2)
      );
      builder.addPiece(start);
      start.addChildren(start, builder, context.random());
      List<StructurePiece> pendingChildren = start.pendingChildren;

      while (!pendingChildren.isEmpty()) {
         int pos = context.random().nextInt(pendingChildren.size());
         StructurePiece structurePiece = pendingChildren.remove(pos);
         structurePiece.addChildren(start, builder, context.random());
      }

      builder.moveInsideHeights(context.random(), 48, 70);
   }

   @Override
   public StructureType<?> type() {
      return StructureType.FORTRESS;
   }
}
