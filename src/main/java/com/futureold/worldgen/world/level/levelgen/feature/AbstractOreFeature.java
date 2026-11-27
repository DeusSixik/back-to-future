// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.AbstractOreFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.datafixers.util.Function3;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;

public abstract class AbstractOreFeature implements Feature {
   protected final List<BlockReplacement> targetStates;
   protected final int size;
   protected final float discardChanceOnAirExposure;

   public AbstractOreFeature(final List<BlockReplacement> targetStates, final int size, final float discardChanceOnAirExposure) {
      this.targetStates = targetStates;
      this.size = size;
      this.discardChanceOnAirExposure = discardChanceOnAirExposure;
   }

   protected static <T extends AbstractOreFeature> MapCodec<T> makeCodec(final Function3<List<BlockReplacement>, Integer, Float, T> constructor) {
      return RecordCodecBuilder.mapCodec(
         i -> i.group(
               Codec.list(BlockReplacement.CODEC).fieldOf("targets").forGetter(AbstractOreFeature::targetStates),
               Codec.intRange(0, 64).fieldOf("size").forGetter(AbstractOreFeature::size),
               Codec.floatRange(0.0F, 1.0F).fieldOf("discard_chance_on_air_exposure").forGetter(AbstractOreFeature::discardChanceOnAirExposure)
            )
            .apply(i, constructor)
      );
   }

   @Override
   public abstract MapCodec<? extends AbstractOreFeature> codec();

   public final List<BlockReplacement> targetStates() {
      return this.targetStates;
   }

   public final int size() {
      return this.size;
   }

   public final float discardChanceOnAirExposure() {
      return this.discardChanceOnAirExposure;
   }

   public boolean canPlaceOre(
      final BlockState state,
      final Function<BlockPos, BlockState> blockGetter,
      final RandomSource random,
      final BlockReplacement targetState,
      final BlockPos.MutableBlockPos orePos
   ) {
      if (!targetState.target().test(state, orePos, random)) {
         return false;
      } else {
         return shouldSkipAirCheck(random, this.discardChanceOnAirExposure) ? true : !isAdjacentToAir(blockGetter, orePos);
      }
   }

   public static boolean isAdjacentToAir(final Function<BlockPos, BlockState> blockGetter, final BlockPos pos) {
      return checkNeighbors(blockGetter, pos, BlockBehaviour.BlockStateBase::isAir);
   }

   public static boolean checkNeighbors(final Function<BlockPos, BlockState> blockGetter, final BlockPos pos, final Predicate<BlockState> predicate) {
      BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();

      for (Direction direction : Direction.values()) {
         neighborPos.setWithOffset(pos, direction);
         if (predicate.test(blockGetter.apply(neighborPos))) {
            return true;
         }
      }

      return false;
   }

   private static boolean shouldSkipAirCheck(final RandomSource random, final float discardChanceOnAirExposure) {
      if (discardChanceOnAirExposure <= 0.0F) {
         return true;
      } else {
         return discardChanceOnAirExposure >= 1.0F ? false : random.nextFloat() >= discardChanceOnAirExposure;
      }
   }
}
