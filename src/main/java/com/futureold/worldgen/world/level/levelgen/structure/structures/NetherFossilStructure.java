// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.structure.structures.NetherFossilStructure (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.structures;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.levelgen.NoiseColumn;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;
import com.futureold.worldgen.world.level.levelgen.WorldgenRandom;
import com.futureold.worldgen.world.level.levelgen.heightproviders.HeightProvider;
import com.futureold.worldgen.world.level.levelgen.structure.Structure;
import com.futureold.worldgen.world.level.levelgen.structure.StructureType;

public class NetherFossilStructure extends Structure {
   public static final MapCodec<NetherFossilStructure> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(settingsCodec(i), HeightProvider.CODEC.fieldOf("height").forGetter(c -> c.height)).apply(i, NetherFossilStructure::new)
   );
   public final HeightProvider height;

   public NetherFossilStructure(final Structure.StructureSettings settings, final HeightProvider height) {
      super(settings);
      this.height = height;
   }

   @Override
   public Optional<Structure.GenerationStub> findGenerationPoint(final Structure.GenerationContext context) {
      WorldgenRandom random = context.random();
      int blockX = context.chunkPos().getMinBlockX() + random.nextInt(16);
      int blockZ = context.chunkPos().getMinBlockZ() + random.nextInt(16);
      int seaLevel = context.chunkGenerator().getSeaLevel();
      int y = this.height.sample(random, VerticalAnchor.Context.from(context.chunkGenerator(), context.heightAccessor()));
      NoiseColumn column = context.chunkGenerator().getBaseColumn(blockX, blockZ, context.heightAccessor(), context.randomState());

      while (y > seaLevel) {
         y--;
         if (column.isEmpty(y + 1) && column.isSolid(y)) {
            break;
         }
      }

      if (y <= seaLevel) {
         return Optional.empty();
      }

      BlockPos position = new BlockPos(blockX, y, blockZ);
      return Optional.of(
         new Structure.GenerationStub(position, builder -> NetherFossilPieces.addPieces(com.futureold.worldgen.world.level.levelgen.structure.templatesystem.StructureTemplateManager.INSTANCE /* futureold: the mod's templates */, builder, random, position))
      );
   }

   @Override
   public StructureType<?> type() {
      return StructureType.NETHER_FOSSIL;
   }
}
