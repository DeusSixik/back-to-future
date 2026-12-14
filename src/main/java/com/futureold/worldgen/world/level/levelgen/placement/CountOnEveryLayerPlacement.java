// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.placement.CountOnEveryLayerPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.function.Consumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.ConstantInt;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.levelgen.Heightmap;

@Deprecated
public record CountOnEveryLayerPlacement(IntProvider count) implements PlacementModifier {
   public static final MapCodec<CountOnEveryLayerPlacement> CODEC = IntProviders.codec(0, 256)
      .fieldOf("count")
      .xmap(CountOnEveryLayerPlacement::new, CountOnEveryLayerPlacement::count);

   public static CountOnEveryLayerPlacement of(final IntProvider count) {
      return new CountOnEveryLayerPlacement(count);
   }

   public static CountOnEveryLayerPlacement of(final int count) {
      return of(ConstantInt.of(count));
   }

   @Override
   public void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
      int layer = 0;

      boolean foundAny;
      do {
         foundAny = false;

         for (int i = 0; i < this.count.sample(random); i++) {
            int x = random.nextInt(16) + origin.getX();
            int z = random.nextInt(16) + origin.getZ();
            int startY = context.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            int y = findOnGroundYPosition(context, x, startY, z, layer);
            if (y != Integer.MAX_VALUE) {
               output.accept(new BlockPos(x, y, z));
               foundAny = true;
            }
         }

         layer++;
      } while (foundAny);
   }

   @Override
   public InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
      return new InclusiveRange<>(inputDomain.minInclusive(), inputDomain.maxInclusive() + 16 - 1);
   }

   @Override
   public MapCodec<CountOnEveryLayerPlacement> codec() {
      return CODEC;
   }

   private static int findOnGroundYPosition(final PlacementContext context, final int xStart, final int yStart, final int zStart, final int layerToPlaceOn) {
      BlockPos.MutableBlockPos currentPos = new BlockPos.MutableBlockPos(xStart, yStart, zStart);
      int currentLayer = 0;
      BlockState currentBlock = context.getBlockState(currentPos);

      for (int y = yStart; y >= context.getMinY() + 1; y--) {
         currentPos.setY(y - 1);
         BlockState belowBlock = context.getBlockState(currentPos);
         if (!isEmpty(belowBlock) && isEmpty(currentBlock) && !belowBlock.is(Blocks.BEDROCK)) {
            if (currentLayer == layerToPlaceOn) {
               return currentPos.getY() + 1;
            }

            currentLayer++;
         }

         currentBlock = belowBlock;
      }

      return Integer.MAX_VALUE;
   }

   private static boolean isEmpty(final BlockState blockState) {
      return blockState.isAir() || blockState.is(Blocks.WATER) || blockState.is(Blocks.LAVA);
   }
}
