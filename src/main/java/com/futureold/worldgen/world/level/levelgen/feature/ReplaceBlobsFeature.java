// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.ReplaceBlobsFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.annotations.Nullable;

public record ReplaceBlobsFeature(BlockState targetState, BlockState replaceState, IntProvider radius) implements Feature {
   public static final MapCodec<ReplaceBlobsFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            BlockState.CODEC.fieldOf("target").forGetter(ReplaceBlobsFeature::targetState),
            BlockState.CODEC.fieldOf("state").forGetter(ReplaceBlobsFeature::replaceState),
            IntProviders.codec(0, 12).fieldOf("radius").forGetter(ReplaceBlobsFeature::radius)
         )
         .apply(i, ReplaceBlobsFeature::new)
   );

   @Override
   public MapCodec<ReplaceBlobsFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      Block targetBlock = this.targetState.getBlock();
      BlockPos centerPos = findTarget(level, origin.mutable().clamp(Direction.Axis.Y, level.getMinY() + 1, level.getMaxY()), targetBlock);
      if (centerPos == null) {
         return false;
      }

      int radiusX = this.radius.sample(random);
      int radiusY = this.radius.sample(random);
      int radiusZ = this.radius.sample(random);
      int maximumRadius = Math.max(radiusX, Math.max(radiusY, radiusZ));
      boolean replacedAny = false;

      for (BlockPos pos : BlockPos.withinBoxByManhattanDistance(centerPos, radiusX, radiusY, radiusZ)) {
         if (pos.distManhattan(centerPos) > maximumRadius) {
            break;
         }

         BlockState blockState = level.getBlockState(pos);
         if (blockState.is(targetBlock)) {
            this.setBlock(level, pos, this.replaceState);
            replacedAny = true;
         }
      }

      return replacedAny;
   }

   private static @Nullable BlockPos findTarget(final LevelAccessor level, final BlockPos.MutableBlockPos cursor, final Block target) {
      while (cursor.getY() > level.getMinY() + 1) {
         BlockState blockState = level.getBlockState(cursor);
         if (blockState.is(target)) {
            return cursor;
         }

         cursor.move(Direction.DOWN);
      }

      return null;
   }
}
