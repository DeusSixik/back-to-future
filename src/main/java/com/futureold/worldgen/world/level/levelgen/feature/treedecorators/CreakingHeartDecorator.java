// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.feature.treedecorators.CreakingHeartDecorator (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.treedecorators;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.tags.BlockTags;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.CreakingHeartBlock;
import com.futureold.worldgen.world.level.block.state.properties.CreakingHeartState;

public class CreakingHeartDecorator extends TreeDecorator {
   public static final MapCodec<CreakingHeartDecorator> CODEC = Codec.floatRange(0.0F, 1.0F)
      .fieldOf("probability")
      .xmap(CreakingHeartDecorator::new, d -> d.probability);
   private final float probability;

   public CreakingHeartDecorator(final float probability) {
      this.probability = probability;
   }

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.CREAKING_HEART;
   }

   @Override
   public void place(final TreeDecorator.Context context) {
      RandomSource random = context.random();
      List<BlockPos> logs = context.logs();
      if (!logs.isEmpty()) {
         if (!(random.nextFloat() >= this.probability)) {
            List<BlockPos> heartPlacements = new ArrayList<>(logs);
            Util.shuffle(heartPlacements, random);
            Optional<BlockPos> targetPos = heartPlacements.stream().filter(pos -> {
               for (Direction dir : Direction.values()) {
                  if (!context.checkBlock(pos.relative(dir), state -> state.is(BlockTags.LOGS))) {
                     return false;
                  }
               }

               return true;
            }).findFirst();
            if (!targetPos.isEmpty()) {
               context.setBlock(
                  targetPos.get(),
                  Blocks.CREAKING_HEART
                     .defaultBlockState()
                     .setValue(CreakingHeartBlock.STATE, CreakingHeartState.DORMANT)
                     .setValue(CreakingHeartBlock.NATURAL, true)
               );
            }
         }
      }
   }
}
