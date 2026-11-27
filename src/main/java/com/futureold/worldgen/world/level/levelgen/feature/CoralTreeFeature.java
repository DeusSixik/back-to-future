// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.CoralTreeFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.placement.PlacedFeature;

public record CoralTreeFeature(Holder<PlacedFeature> feature) implements Feature {
   public static final MapCodec<CoralTreeFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(PlacedFeature.CODEC.fieldOf("feature").forGetter(CoralTreeFeature::feature)).apply(i, CoralTreeFeature::new)
   );

   @Override
   public MapCodec<CoralTreeFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      BlockPos.MutableBlockPos mutPos = origin.mutable();
      int trunckHeight = random.nextInt(3) + 1;

      for (int i = 0; i < trunckHeight; i++) {
         if (!this.feature.value().place(level, chunkGenerator, random, mutPos)) {
            return true;
         }

         mutPos.move(Direction.UP);
      }

      BlockPos trunckTopPos = mutPos.immutable();
      int nBranches = random.nextInt(3) + 2;
      List<Direction> directions = Direction.Plane.HORIZONTAL.shuffledCopy(random);

      for (Direction branchDirection : directions.subList(0, nBranches)) {
         mutPos.set(trunckTopPos);
         mutPos.move(branchDirection);
         int branchHeight = random.nextInt(5) + 2;
         int segmentLength = 0;

         for (int j = 0; j < branchHeight && this.feature.value().place(level, chunkGenerator, random, mutPos); j++) {
            segmentLength++;
            mutPos.move(Direction.UP);
            if (j == 0 || segmentLength >= 2 && random.nextFloat() < 0.25F) {
               mutPos.move(branchDirection);
               segmentLength = 0;
            }
         }
      }

      return true;
   }
}
