// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.BlueIceFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;

public record BlueIceFeature() implements Feature {
   public static final MapCodec<BlueIceFeature> CODEC = MapCodec.unit(BlueIceFeature::new);

   @Override
   public MapCodec<BlueIceFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      if (origin.getY() > level.getSeaLevel() - 1) {
         return false;
      }

      if (!level.getBlockState(origin).is(Blocks.WATER) && !level.getBlockState(origin.below()).is(Blocks.WATER)) {
         return false;
      }

      boolean foundPackedIce = false;

      for (Direction direction : Direction.values()) {
         if (direction != Direction.DOWN && level.getBlockState(origin.relative(direction)).is(Blocks.PACKED_ICE)) {
            foundPackedIce = true;
            break;
         }
      }

      if (!foundPackedIce) {
         return false;
      }

      level.setBlock(origin, Blocks.BLUE_ICE.defaultBlockState(), 2);

      for (int i = 0; i < 200; i++) {
         int yOff = random.nextInt(5) - random.nextInt(6);
         int xzDiff = 3;
         if (yOff < 2) {
            xzDiff += yOff / 2;
         }

         if (xzDiff >= 1) {
            BlockPos placePos = origin.offset(random.nextInt(xzDiff) - random.nextInt(xzDiff), yOff, random.nextInt(xzDiff) - random.nextInt(xzDiff));
            BlockState placeState = level.getBlockState(placePos);
            if (placeState.isAir() || placeState.is(Blocks.WATER) || placeState.is(Blocks.PACKED_ICE) || placeState.is(Blocks.ICE)) {
               for (Direction direction : Direction.values()) {
                  BlockState relativeBlockState = level.getBlockState(placePos.relative(direction));
                  if (relativeBlockState.is(Blocks.BLUE_ICE)) {
                     level.setBlock(placePos, Blocks.BLUE_ICE.defaultBlockState(), 2);
                     break;
                  }
               }
            }
         }
      }

      return true;
   }
}
