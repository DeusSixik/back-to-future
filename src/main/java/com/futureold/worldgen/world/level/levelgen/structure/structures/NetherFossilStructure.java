// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.structure.structures.NetherFossilStructure (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.structure.structures;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.EmptyBlockGetter;
import com.futureold.worldgen.world.level.NoiseColumn;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.WorldGenerationContext;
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
      WorldGenerationContext generationContext = new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor());
      int y = this.height.sample(random, generationContext);
      NoiseColumn column = context.chunkGenerator().getBaseColumn(blockX, blockZ, context.heightAccessor(), context.randomState());
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(blockX, y, blockZ);

      while (y > seaLevel) {
         BlockState current = column.getBlock(y);
         BlockState below = column.getBlock(--y);
         if (current.isAir() && (below.is(Blocks.SOUL_SAND) || below.isFaceSturdy(EmptyBlockGetter.INSTANCE, pos.setY(y), Direction.UP))) {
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
