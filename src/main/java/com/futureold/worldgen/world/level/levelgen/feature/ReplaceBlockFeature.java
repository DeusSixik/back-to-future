// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.ReplaceBlockFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;

public record ReplaceBlockFeature(List<BlockReplacement> replacements) implements Feature {
   public static final MapCodec<ReplaceBlockFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Codec.list(BlockReplacement.CODEC).fieldOf("targets").forGetter(ReplaceBlockFeature::replacements)).apply(i, ReplaceBlockFeature::new)
   );

   @Override
   public MapCodec<ReplaceBlockFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      for (BlockReplacement replacement : this.replacements) {
         if (replacement.target().test(level.getBlockState(origin), origin, random)) {
            level.setBlock(origin, replacement.state(), 2);
            break;
         }
      }

      return true;
   }
}
