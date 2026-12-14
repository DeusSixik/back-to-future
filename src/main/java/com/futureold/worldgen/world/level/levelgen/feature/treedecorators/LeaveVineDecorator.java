// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.treedecorators.LeaveVineDecorator (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.treedecorators;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.VineBlock;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;

public class LeaveVineDecorator extends TreeDecorator {
   public static final MapCodec<LeaveVineDecorator> CODEC = Codec.floatRange(0.0F, 1.0F)
      .fieldOf("probability")
      .xmap(LeaveVineDecorator::new, d -> d.probability);
   private final float probability;

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.LEAVE_VINE;
   }

   public LeaveVineDecorator(final float probability) {
      this.probability = probability;
   }

   @Override
   public void place(final TreeDecorator.Context context) {
      RandomSource random = context.random();
      context.leaves().forEach(pos -> {
         if (random.nextFloat() < this.probability) {
            BlockPos west = pos.west();
            if (context.isAir(west)) {
               addHangingVine(west, VineBlock.EAST, context);
            }
         }

         if (random.nextFloat() < this.probability) {
            BlockPos east = pos.east();
            if (context.isAir(east)) {
               addHangingVine(east, VineBlock.WEST, context);
            }
         }

         if (random.nextFloat() < this.probability) {
            BlockPos north = pos.north();
            if (context.isAir(north)) {
               addHangingVine(north, VineBlock.SOUTH, context);
            }
         }

         if (random.nextFloat() < this.probability) {
            BlockPos south = pos.south();
            if (context.isAir(south)) {
               addHangingVine(south, VineBlock.NORTH, context);
            }
         }
      });
   }

   private static void addHangingVine(BlockPos pos, final BooleanProperty direction, final TreeDecorator.Context context) {
      context.placeVine(pos, direction);
      int maxDir = 4;

      for (BlockPos var4 = pos.below(); context.isAir(var4) && maxDir > 0; maxDir--) {
         context.placeVine(var4, direction);
         var4 = var4.below();
      }
   }
}
