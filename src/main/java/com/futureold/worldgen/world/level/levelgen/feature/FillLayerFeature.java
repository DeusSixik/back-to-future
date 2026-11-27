// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.FillLayerFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.dimension.DimensionType;

public record FillLayerFeature(int height, BlockState state) implements Feature {
   public static final MapCodec<FillLayerFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.intRange(0, DimensionType.Y_SIZE).fieldOf("height").forGetter(FillLayerFeature::height),
            BlockState.CODEC.fieldOf("state").forGetter(FillLayerFeature::state)
         )
         .apply(i, FillLayerFeature::new)
   );

   @Override
   public MapCodec<FillLayerFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

      for (int dx = 0; dx < 16; dx++) {
         for (int dz = 0; dz < 16; dz++) {
            int x = origin.getX() + dx;
            int z = origin.getZ() + dz;
            int y = level.getMinY() + this.height;
            pos.set(x, y, z);
            if (level.getBlockState(pos).isAir()) {
               level.setBlock(pos, this.state, 2);
            }
         }
      }

      return true;
   }
}
