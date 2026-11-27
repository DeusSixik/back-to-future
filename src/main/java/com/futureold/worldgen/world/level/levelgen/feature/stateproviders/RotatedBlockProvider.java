// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.stateproviders.RotatedBlockProvider (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.stateproviders;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;

public record RotatedBlockProvider(Holder<BlockStateProvider> state, Optional<Direction> direction) implements BlockStateProvider {
   public static final MapCodec<RotatedBlockProvider> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            BlockStateProvider.CODEC.fieldOf("state").forGetter(RotatedBlockProvider::state),
            Direction.CODEC.optionalFieldOf("direction").forGetter(RotatedBlockProvider::direction)
         )
         .apply(i, RotatedBlockProvider::new)
   );

   public RotatedBlockProvider(final BlockStateProvider state) {
      this(Holder.direct(state), Optional.empty());
   }

   @Override
   public MapCodec<RotatedBlockProvider> codec() {
      return CODEC;
   }

   @Override
   public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
      Direction direction = this.direction.orElseGet(() -> Direction.getRandom(random));
      BlockState newState = this.state
         .value()
         .getState(level, random, pos)
         .trySetValue(BlockStateProperties.AXIS, direction.getAxis())
         .trySetValue(BlockStateProperties.FACING, direction);
      return direction.getAxis().isHorizontal() ? newState.trySetValue(BlockStateProperties.HORIZONTAL_FACING, direction) : newState;
   }
}
