// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.ProjectedRandomPatchySquare (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.Mth;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.blockpredicates.BlockPredicate;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record ProjectedRandomPatchySquare(Holder<BlockStateProvider> block, BlockPredicate projectThrough, IntProvider size, int maxProjectionHeight)
   implements Feature {
   public static final MapCodec<ProjectedRandomPatchySquare> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            BlockStateProvider.CODEC.fieldOf("block").forGetter(ProjectedRandomPatchySquare::block),
            BlockPredicate.CODEC.fieldOf("project_through").forGetter(ProjectedRandomPatchySquare::projectThrough),
            IntProviders.codec(1, 16).fieldOf("size").forGetter(ProjectedRandomPatchySquare::size),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("max_projection_height").forGetter(ProjectedRandomPatchySquare::maxProjectionHeight)
         )
         .apply(i, ProjectedRandomPatchySquare::new)
   );

   @Override
   public MapCodec<ProjectedRandomPatchySquare> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos pos) {
      BlockPos.MutableBlockPos basePos = new BlockPos.MutableBlockPos();
      BlockPos.MutableBlockPos tmpPos = new BlockPos.MutableBlockPos();
      int size = this.size.sample(random);
      int bound = Mth.square(size) + 1;

      for (int dx = -size; dx <= size; dx++) {
         for (int dz = -size; dz <= size; dz++) {
            int probability = Mth.abs(dx) * Mth.abs(dz);
            if (random.nextInt(bound) < bound - probability) {
               basePos.setWithOffset(pos, dx, 0, dz);
               int drop = this.maxProjectionHeight;

               while (this.projectThrough.test(level, tmpPos.setWithOffset(basePos, Direction.DOWN))) {
                  basePos.move(Direction.DOWN);
                  if (--drop <= 0) {
                     break;
                  }
               }

               BlockState state = this.block.value().getOptionalState(level, random, basePos);
               if (state != null) {
                  level.setBlock(basePos, state, 2);
               }
            }
         }
      }

      return true;
   }
}
