// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.stateproviders;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.Block;
import com.futureold.worldgen.world.level.block.state.BlockState;

public record CopyPropertiesProvider(Holder<BlockStateProvider> source) implements BlockStateProvider {
   public static final MapCodec<CopyPropertiesProvider> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(BlockStateProvider.CODEC.fieldOf("source").forGetter(CopyPropertiesProvider::source)).apply(i, CopyPropertiesProvider::new)
   );

   public CopyPropertiesProvider(final Block block) {
      this(BlockStateProvider.holderOf(block));
   }

   @Override
   public MapCodec<CopyPropertiesProvider> codec() {
      return CODEC;
   }

   @Override
   public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
      return this.source.value().getState(level, random, pos).withPropertiesOf(level.getBlockState(pos));
   }
}
