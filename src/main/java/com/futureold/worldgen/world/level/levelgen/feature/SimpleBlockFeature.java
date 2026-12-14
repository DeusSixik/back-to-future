// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.SimpleBlockFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.DoublePlantBlock;
import com.futureold.worldgen.world.level.block.MossyCarpetBlock;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record SimpleBlockFeature(Holder<BlockStateProvider> toPlace, boolean scheduleTick) implements Feature {
   public static final MapCodec<SimpleBlockFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            BlockStateProvider.CODEC.fieldOf("to_place").forGetter(SimpleBlockFeature::toPlace),
            Codec.BOOL.optionalFieldOf("schedule_tick", false).forGetter(SimpleBlockFeature::scheduleTick)
         )
         .apply(i, SimpleBlockFeature::new)
   );

   public SimpleBlockFeature(final Holder<BlockStateProvider> toPlace) {
      this(toPlace, false);
   }

   public SimpleBlockFeature(final BlockStateProvider toPlace) {
      this(Holder.direct(toPlace));
   }

   @Override
   public MapCodec<SimpleBlockFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      BlockState stateToPlace = this.toPlace.value().getOptionalState(level, random, origin);
      if (stateToPlace == null) {
         return false;
      }

      if (!stateToPlace.canSurvive(level, origin)) {
         return false;
      }

      if (stateToPlace.getBlock() instanceof DoublePlantBlock) {
         BlockState aboveState = level.getBlockState(origin.above());
         if (!aboveState.isAir() && (!Objects.equals(stateToPlace.getFluidState(), aboveState.getFluidState()) || !aboveState.canBeReplaced())) {
            return false;
         }

         DoublePlantBlock.placeAt(level, stateToPlace, origin, 2);
      } else if (stateToPlace.getBlock() instanceof MossyCarpetBlock) {
         MossyCarpetBlock.placeAt(level, origin, level.getRandom(), 2);
      } else {
         level.setBlock(origin, stateToPlace, 2);
      }

      if (this.scheduleTick) {
         level.scheduleTick(origin, level.getBlockState(origin).getBlock(), 1);
      }

      return true;
   }
}
