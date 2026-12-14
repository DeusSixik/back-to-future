// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.VinesFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.VineBlock;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;

public record VinesFeature() implements Feature {
   public static final MapCodec<VinesFeature> CODEC = MapCodec.unit(VinesFeature::new);

   @Override
   public MapCodec<VinesFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      if (!level.isEmptyBlock(origin)) {
         return false;
      }

      for (Direction direction : Direction.values()) {
         if (direction != Direction.DOWN && VineBlock.isAcceptableNeighbour(level, origin.relative(direction), direction)) {
            level.setBlock(origin, Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(direction), true), 2);
            return true;
         }
      }

      return false;
   }
}
