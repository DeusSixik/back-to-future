// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.treedecorators.TrunkVineDecorator (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.treedecorators;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.VineBlock;

public class TrunkVineDecorator extends TreeDecorator {
   public static final MapCodec<TrunkVineDecorator> CODEC = MapCodec.unit(() -> TrunkVineDecorator.INSTANCE);
   public static final TrunkVineDecorator INSTANCE = new TrunkVineDecorator();

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.TRUNK_VINE;
   }

   @Override
   public void place(final TreeDecorator.Context context) {
      RandomSource random = context.random();
      context.logs().forEach(pos -> {
         if (random.nextInt(3) > 0) {
            BlockPos west = pos.west();
            if (context.isAir(west)) {
               context.placeVine(west, VineBlock.EAST);
            }
         }

         if (random.nextInt(3) > 0) {
            BlockPos east = pos.east();
            if (context.isAir(east)) {
               context.placeVine(east, VineBlock.WEST);
            }
         }

         if (random.nextInt(3) > 0) {
            BlockPos north = pos.north();
            if (context.isAir(north)) {
               context.placeVine(north, VineBlock.SOUTH);
            }
         }

         if (random.nextInt(3) > 0) {
            BlockPos south = pos.south();
            if (context.isAir(south)) {
               context.placeVine(south, VineBlock.NORTH);
            }
         }
      });
   }
}
