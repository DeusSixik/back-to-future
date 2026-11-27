// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.treedecorators.CocoaDecorator (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.treedecorators;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.CocoaBlock;

public class CocoaDecorator extends TreeDecorator {
   public static final MapCodec<CocoaDecorator> CODEC = Codec.floatRange(0.0F, 1.0F).fieldOf("probability").xmap(CocoaDecorator::new, d -> d.probability);
   private final float probability;

   public CocoaDecorator(final float probability) {
      this.probability = probability;
   }

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.COCOA;
   }

   @Override
   public void place(final TreeDecorator.Context context) {
      RandomSource random = context.random();
      if (!(random.nextFloat() >= this.probability)) {
         List<BlockPos> logs = context.logs();
         if (!logs.isEmpty()) {
            int treeY = logs.getFirst().getY();
            logs.stream()
               .filter(pos -> pos.getY() - treeY <= 2)
               .forEach(
                  pos -> {
                     for (Direction direction : Direction.Plane.HORIZONTAL) {
                        if (random.nextFloat() <= 0.25F) {
                           Direction opposite = direction.getOpposite();
                           BlockPos cocoaPos = pos.offset(opposite.getStepX(), 0, opposite.getStepZ());
                           if (context.isAir(cocoaPos)) {
                              context.setBlock(
                                 cocoaPos, Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.AGE, random.nextInt(3)).setValue(CocoaBlock.FACING, direction)
                              );
                           }
                        }
                     }
                  }
               );
         }
      }
   }
}
