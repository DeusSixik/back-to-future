// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.treedecorators.AttachedToLogsDecorator (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.treedecorators;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.core.Holder;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class AttachedToLogsDecorator extends TreeDecorator {
   public static final MapCodec<AttachedToLogsDecorator> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(p -> p.probability),
            BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(p -> p.blockProvider),
            ExtraCodecs.nonEmptyList(Direction.CODEC.listOf()).fieldOf("directions").forGetter(p -> p.directions)
         )
         .apply(i, AttachedToLogsDecorator::new)
   );
   private final float probability;
   private final Holder<BlockStateProvider> blockProvider;
   private final List<Direction> directions;

   public AttachedToLogsDecorator(final float probability, final Holder<BlockStateProvider> blockProvider, final List<Direction> directions) {
      this.probability = probability;
      this.blockProvider = blockProvider;
      this.directions = directions;
   }

   @Override
   public void place(final TreeDecorator.Context context) {
      RandomSource random = context.random();

      for (BlockPos logsPos : Util.shuffledCopy(context.logs(), random)) {
         Direction direction = Util.getRandom(this.directions, random);
         BlockPos placementPos = logsPos.relative(direction);
         if (random.nextFloat() <= this.probability && context.isAir(placementPos)) {
            context.setBlock(placementPos, this.blockProvider.value().getState(context.level(), random, placementPos));
         }
      }
   }

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.ATTACHED_TO_LOGS;
   }
}
