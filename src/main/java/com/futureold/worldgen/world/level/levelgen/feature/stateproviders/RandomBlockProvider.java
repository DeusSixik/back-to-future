// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.stateproviders.RandomBlockProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.stateproviders;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.HolderSet;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.annotations.Nullable;

public record RandomBlockProvider(HolderSet<Block> blocks) implements BlockStateProvider {
   public static final MapCodec<RandomBlockProvider> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("blocks").forGetter(RandomBlockProvider::blocks)).apply(i, RandomBlockProvider::new)
   );

   @Override
   public MapCodec<RandomBlockProvider> codec() {
      return CODEC;
   }

   @Override
   public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
      return this.getState(random).orElseGet(() -> level.getBlockState(pos));
   }

   @Override
   public @Nullable BlockState getOptionalState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
      return this.getState(random).orElse(null);
   }

   private Optional<BlockState> getState(final RandomSource random) {
      return this.blocks.getRandomElement(random).map(Holder::value).map(Block::defaultBlockState);
   }
}
