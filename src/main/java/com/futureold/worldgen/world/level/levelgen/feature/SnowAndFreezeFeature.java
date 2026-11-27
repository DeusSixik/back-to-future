// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.SnowAndFreezeFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.biome.Biome;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.SnowyBlock;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.Heightmap;

public record SnowAndFreezeFeature() implements Feature {
   public static final MapCodec<SnowAndFreezeFeature> CODEC = MapCodec.unit(SnowAndFreezeFeature::new);

   @Override
   public MapCodec<SnowAndFreezeFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      BlockPos.MutableBlockPos topPos = new BlockPos.MutableBlockPos();
      BlockPos.MutableBlockPos belowPos = new BlockPos.MutableBlockPos();

      for (int dx = 0; dx < 16; dx++) {
         for (int dz = 0; dz < 16; dz++) {
            int x = origin.getX() + dx;
            int z = origin.getZ() + dz;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            topPos.set(x, y, z);
            belowPos.set(topPos).move(Direction.DOWN, 1);
            Biome biome = level.getBiome(topPos).value();
            if (biome.shouldFreeze(level, belowPos, false)) {
               level.setBlock(belowPos, Blocks.ICE.defaultBlockState(), 2);
            }

            if (biome.shouldSnow(level, topPos)) {
               level.setBlock(topPos, Blocks.SNOW.defaultBlockState(), 2);
               BlockState belowState = level.getBlockState(belowPos);
               if (belowState.hasProperty(SnowyBlock.SNOWY)) {
                  level.setBlock(belowPos, belowState.setValue(SnowyBlock.SNOWY, true), 2);
               }
            }
         }
      }

      return true;
   }
}
