// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.DiskFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.blockpredicates.BlockPredicate;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record DiskFeature(Holder<BlockStateProvider> stateProvider, BlockPredicate target, IntProvider radius, int halfHeight) implements Feature {
   public static final MapCodec<DiskFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            BlockStateProvider.CODEC.fieldOf("state_provider").forGetter(DiskFeature::stateProvider),
            BlockPredicate.CODEC.fieldOf("target").forGetter(DiskFeature::target),
            IntProviders.codec(0, 8).fieldOf("radius").forGetter(DiskFeature::radius),
            Codec.intRange(0, 4).fieldOf("half_height").forGetter(DiskFeature::halfHeight)
         )
         .apply(i, DiskFeature::new)
   );

   @Override
   public MapCodec<DiskFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      boolean placedAny = false;
      int originY = origin.getY();
      int top = originY + this.halfHeight;
      int bottom = originY - this.halfHeight - 1;
      int r = this.radius.sample(random);
      BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

      for (BlockPos columnPos : BlockPos.betweenClosed(origin.offset(-r, 0, -r), origin.offset(r, 0, r))) {
         int xd = columnPos.getX() - origin.getX();
         int zd = columnPos.getZ() - origin.getZ();
         if (xd * xd + zd * zd <= r * r) {
            placedAny |= this.placeColumn(level, random, top, bottom, mutablePos.set(columnPos));
         }
      }

      return placedAny;
   }

   private boolean placeColumn(final WorldGenLevel level, final RandomSource random, final int top, final int bottom, final BlockPos.MutableBlockPos pos) {
      boolean placedAny = false;
      boolean placedAbove = false;

      for (int y = top; y > bottom; y--) {
         pos.setY(y);
         if (this.target.test(level, pos)) {
            BlockState state = this.stateProvider.value().getOptionalState(level, random, pos);
            if (state != null) {
               level.setBlock(pos, state, 2);
               if (!placedAbove) {
                  this.markAboveForPostProcessing(level, pos);
               }

               placedAny = true;
               placedAbove = true;
            }
         } else {
            placedAbove = false;
         }
      }

      return placedAny;
   }
}
