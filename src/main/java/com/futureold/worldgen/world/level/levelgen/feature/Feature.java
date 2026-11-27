// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.Feature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.function.Predicate;
import java.util.stream.Stream;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelWriter;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;

public interface Feature {
   Codec<Feature> DIRECT_CODEC = BuiltInRegistries.FEATURE_TYPE.byNameCodec().dispatch(Feature::codec, t -> t);
   Codec<Holder<Feature>> CODEC = RegistryCodecs.holder(Registries.FEATURE, DIRECT_CODEC);
   Codec<HolderSet<Feature>> LIST_CODEC = RegistryCodecs.holderSet(Registries.FEATURE, DIRECT_CODEC);

   MapCodec<? extends Feature> codec();

   boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin);

   default Stream<Holder<Feature>> getSubFeatures() {
      return Stream.empty();
   }

   default void setBlock(final LevelWriter level, final BlockPos pos, final BlockState blockState) {
      level.setBlockAndUpdate(pos, blockState);
   }

   default void safeSetBlock(final WorldGenLevel level, final BlockPos pos, final BlockState state, final Predicate<BlockState> canReplace) {
      if (canReplace.test(level.getBlockState(pos))) {
         level.setBlock(pos, state, 2);
      }
   }

   default void markAboveForPostProcessing(final WorldGenLevel level, final BlockPos placePos) {
      BlockPos.MutableBlockPos pos = placePos.mutable();

      for (int i = 0; i < 2; i++) {
         pos.move(Direction.UP);
         if (level.getBlockState(pos).isAir()) {
            return;
         }

         level.getChunk(pos).markPosForPostProcessing(pos);
      }
   }
}
