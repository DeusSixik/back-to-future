// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.stateproviders;

import com.futureold.worldgen.datafixers.util.Either;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.core.registries.Registries;
import com.futureold.worldgen.core.registries.codec.RegistryCodecs;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.annotations.Nullable;

public interface BlockStateProvider {
   Codec<BlockStateProvider> TYPED_CODEC = BuiltInRegistries.BLOCK_STATE_PROVIDER_TYPE.byNameCodec().dispatch(BlockStateProvider::codec, c -> c);
   Codec<Either<BlockState, BlockStateProvider>> STATE_OR_PROVIDER_CODEC = Codec.xor(BlockState.FULL_CODEC, TYPED_CODEC);
   Codec<BlockStateProvider> DIRECT_CODEC = STATE_OR_PROVIDER_CODEC.xmap(
      e -> (BlockStateProvider)e.map(SimpleStateProvider::new, s -> s),
      provider -> provider instanceof SimpleStateProvider(BlockState state) ? Either.left(state) : Either.right(provider)
   );
   Codec<Holder<BlockStateProvider>> CODEC = RegistryCodecs.holder(Registries.BLOCK_STATE_PROVIDER, DIRECT_CODEC);

   static SimpleStateProvider of(final BlockState state) {
      return new SimpleStateProvider(state);
   }

   static SimpleStateProvider of(final Block block) {
      return new SimpleStateProvider(block.defaultBlockState());
   }

   static Holder<BlockStateProvider> holderOf(final BlockState state) {
      return Holder.direct(of(state));
   }

   static Holder<BlockStateProvider> holderOf(final Block block) {
      return Holder.direct(of(block));
   }

   MapCodec<? extends BlockStateProvider> codec();

   BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos);

   default @Nullable BlockState getOptionalState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
      return this.getState(level, random, pos);
   }
}
