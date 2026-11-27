// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.ChorusPlantFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.ChorusFlowerBlock;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;

public record ChorusPlantFeature() implements Feature {
   public static final MapCodec<ChorusPlantFeature> CODEC = MapCodec.unit(ChorusPlantFeature::new);

   @Override
   public MapCodec<ChorusPlantFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      if (level.isEmptyBlock(origin) && level.getBlockState(origin.below()).is(BlockTags.SUPPORTS_CHORUS_PLANT)) {
         ChorusFlowerBlock.generatePlant(level, origin, random, 8);
         return true;
      } else {
         return false;
      }
   }
}
