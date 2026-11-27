// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.EndPodiumFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.WallTorchBlock;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;

public record EndPodiumFeature(boolean active) implements Feature {
   public static final int PODIUM_RADIUS = 4;
   public static final int PODIUM_PILLAR_HEIGHT = 4;
   public static final int RIM_RADIUS = 1;
   public static final float CORNER_ROUNDING = 0.5F;
   public static final MapCodec<EndPodiumFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Codec.BOOL.optionalFieldOf("active", false).forGetter(EndPodiumFeature::active)).apply(i, EndPodiumFeature::new)
   );

   @Override
   public MapCodec<EndPodiumFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      for (BlockPos pos : BlockPos.betweenClosed(
         new BlockPos(origin.getX() - 4, origin.getY() - 1, origin.getZ() - 4), new BlockPos(origin.getX() + 4, origin.getY() + 32, origin.getZ() + 4)
      )) {
         boolean insideRim = pos.closerThan(origin, 2.5);
         if (insideRim || pos.closerThan(origin, 3.5)) {
            if (pos.getY() < origin.getY()) {
               if (insideRim) {
                  this.setBlock(level, pos, Blocks.BEDROCK.defaultBlockState());
               } else if (pos.getY() < origin.getY()) {
                  if (this.active) {
                     this.dropPreviousAndSetBlock(level, pos, Blocks.END_STONE);
                  } else {
                     this.setBlock(level, pos, Blocks.END_STONE.defaultBlockState());
                  }
               }
            } else if (pos.getY() > origin.getY()) {
               if (this.active) {
                  this.dropPreviousAndSetBlock(level, pos, Blocks.AIR);
               } else {
                  this.setBlock(level, pos, Blocks.AIR.defaultBlockState());
               }
            } else if (!insideRim) {
               this.setBlock(level, pos, Blocks.BEDROCK.defaultBlockState());
            } else if (this.active) {
               this.dropPreviousAndSetBlock(level, pos, Blocks.END_PORTAL);
            } else {
               this.setBlock(level, pos, Blocks.AIR.defaultBlockState());
            }
         }
      }

      for (int y = 0; y < 4; y++) {
         this.setBlock(level, origin.above(y), Blocks.BEDROCK.defaultBlockState());
      }

      BlockPos centerOfPillar = origin.above(2);

      for (Direction face : Direction.Plane.HORIZONTAL) {
         this.setBlock(level, centerOfPillar.relative(face), Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, face));
      }

      return true;
   }

   private void dropPreviousAndSetBlock(final WorldGenLevel level, final BlockPos pos, final Block block) {
      if (!level.getBlockState(pos).is(block)) {
         level.destroyBlock(pos, true, null);
         this.setBlock(level, pos, block.defaultBlockState());
      }
   }
}
