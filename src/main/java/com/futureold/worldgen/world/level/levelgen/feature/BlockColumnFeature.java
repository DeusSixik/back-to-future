// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.BlockColumnFeature (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.blockpredicates.BlockPredicate;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record BlockColumnFeature(List<BlockColumnFeature.Layer> layers, Direction direction, BlockPredicate allowedPlacement, boolean prioritizeTip)
   implements Feature {
   public static final MapCodec<BlockColumnFeature> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            BlockColumnFeature.Layer.CODEC.listOf().fieldOf("layers").forGetter(BlockColumnFeature::layers),
            Direction.CODEC.fieldOf("direction").forGetter(BlockColumnFeature::direction),
            BlockPredicate.CODEC.fieldOf("allowed_placement").forGetter(BlockColumnFeature::allowedPlacement),
            Codec.BOOL.fieldOf("prioritize_tip").forGetter(BlockColumnFeature::prioritizeTip)
         )
         .apply(i, BlockColumnFeature::new)
   );

   public static BlockColumnFeature.Layer layer(final IntProvider height, final Holder<BlockStateProvider> state) {
      return new BlockColumnFeature.Layer(height, state);
   }

   public static BlockColumnFeature.Layer layer(final IntProvider height, final BlockStateProvider state) {
      return layer(height, Holder.direct(state));
   }

   public static BlockColumnFeature simple(final IntProvider height, final BlockStateProvider state) {
      return new BlockColumnFeature(List.of(layer(height, Holder.direct(state))), Direction.UP, BlockPredicate.ONLY_IN_AIR_PREDICATE, false);
   }

   @Override
   public MapCodec<BlockColumnFeature> codec() {
      return CODEC;
   }

   @Override
   public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
      int layerCount = this.layers.size();
      int[] layerHeights = new int[layerCount];
      int totalHeight = 0;

      for (int i = 0; i < layerCount; i++) {
         layerHeights[i] = this.layers.get(i).height().sample(random);
         totalHeight += layerHeights[i];
      }

      if (totalHeight == 0) {
         return false;
      }

      BlockPos.MutableBlockPos placePos = origin.mutable();
      BlockPos.MutableBlockPos nextPos = placePos.mutable().move(this.direction);

      for (int y = 0; y < totalHeight; y++) {
         if (!this.allowedPlacement.test(level, nextPos)) {
            truncate(layerHeights, totalHeight, y, this.prioritizeTip);
            break;
         }

         nextPos.move(this.direction);
      }

      for (int i = 0; i < layerCount; i++) {
         int count = layerHeights[i];
         if (count != 0) {
            BlockColumnFeature.Layer layer = this.layers.get(i);

            for (int y = 0; y < count; y++) {
               level.setBlock(placePos, layer.state().value().getState(level, random, placePos), 2);
               placePos.move(this.direction);
            }
         }
      }

      return true;
   }

   private static void truncate(final int[] layerHeights, final int totalHeight, final int newHeight, final boolean prioritizeTip) {
      int amountToRemove = totalHeight - newHeight;
      int direction = prioritizeTip ? 1 : -1;
      int start = prioritizeTip ? 0 : layerHeights.length - 1;
      int end = prioritizeTip ? layerHeights.length : -1;

      for (int i = start; i != end && amountToRemove > 0; i += direction) {
         int thisLayer = layerHeights[i];
         int toRemoveFromLayer = Math.min(thisLayer, amountToRemove);
         amountToRemove -= toRemoveFromLayer;
         layerHeights[i] -= toRemoveFromLayer;
      }
   }

   public record Layer(IntProvider height, Holder<BlockStateProvider> state) {
      public static final Codec<BlockColumnFeature.Layer> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               IntProviders.NON_NEGATIVE_CODEC.fieldOf("height").forGetter(BlockColumnFeature.Layer::height),
               BlockStateProvider.CODEC.fieldOf("provider").forGetter(BlockColumnFeature.Layer::state)
            )
            .apply(i, BlockColumnFeature.Layer::new)
      );
   }
}
