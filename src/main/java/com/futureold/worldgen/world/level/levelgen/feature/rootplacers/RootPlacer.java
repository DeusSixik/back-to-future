// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.rootplacers;

import com.futureold.worldgen.datafixers.Products.P3;
import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder.Instance;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder.Mu;
import java.util.Optional;
import java.util.function.BiConsumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.core.registries.BuiltInRegistries;
import com.futureold.worldgen.tags.FluidTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.LevelSimulatedReader;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.levelgen.feature.TreeFeature;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public abstract class RootPlacer {
   public static final Codec<RootPlacer> CODEC = BuiltInRegistries.ROOT_PLACER_TYPE.byNameCodec().dispatch(RootPlacer::type, RootPlacerType::codec);
   protected final IntProvider trunkOffsetY;
   protected final Holder<BlockStateProvider> rootProvider;
   protected final Optional<AboveRootPlacement> aboveRootPlacement;

   protected static <P extends RootPlacer> P3<Mu<P>, IntProvider, Holder<BlockStateProvider>, Optional<AboveRootPlacement>> rootPlacerParts(
      final Instance<P> instance
   ) {
      return instance.group(
         IntProviders.CODEC.fieldOf("trunk_offset_y").forGetter(c -> c.trunkOffsetY),
         BlockStateProvider.CODEC.fieldOf("root_provider").forGetter(c -> c.rootProvider),
         AboveRootPlacement.CODEC.optionalFieldOf("above_root_placement").forGetter(c -> c.aboveRootPlacement)
      );
   }

   public RootPlacer(final IntProvider trunkOffsetY, final Holder<BlockStateProvider> rootProvider, final Optional<AboveRootPlacement> aboveRootPlacement) {
      this.trunkOffsetY = trunkOffsetY;
      this.rootProvider = rootProvider;
      this.aboveRootPlacement = aboveRootPlacement;
   }

   protected abstract RootPlacerType<?> type();

   public abstract boolean placeRoots(
      final WorldGenLevel level,
      final BiConsumer<BlockPos, BlockState> rootSetter,
      final RandomSource random,
      final BlockPos origin,
      final BlockPos trunkOrigin,
      final TreeFeature tree
   );

   protected boolean canPlaceRoot(final LevelSimulatedReader level, final BlockPos pos) {
      return TreeFeature.validTreePos(level, pos);
   }

   protected void placeRoot(
      final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> rootSetter, final RandomSource random, final BlockPos pos, final TreeFeature tree
   ) {
      if (this.canPlaceRoot(level, pos)) {
         rootSetter.accept(pos, this.getPotentiallyWaterloggedState(level, pos, this.rootProvider.value().getState(level, random, pos)));
         if (this.aboveRootPlacement.isPresent()) {
            AboveRootPlacement abovePlacement = this.aboveRootPlacement.get();
            BlockPos above = pos.above();
            if (random.nextFloat() < abovePlacement.aboveRootPlacementChance() && level.isStateAtPosition(above, BlockBehaviour.BlockStateBase::isAir)) {
               rootSetter.accept(
                  above, this.getPotentiallyWaterloggedState(level, above, abovePlacement.aboveRootProvider().value().getState(level, random, above))
               );
            }
         }
      }
   }

   protected BlockState getPotentiallyWaterloggedState(final LevelSimulatedReader level, final BlockPos pos, final BlockState state) {
      if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
         boolean waterlogged = level.isFluidAtPosition(pos, s -> s.is(FluidTags.WATER));
         return state.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
      } else {
         return state;
      }
   }

   public BlockPos getTrunkOrigin(final BlockPos origin, final RandomSource random) {
      return origin.above(this.trunkOffsetY.sample(random));
   }
}
