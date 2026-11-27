// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.treedecorators.PaleMossDecorator (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature.treedecorators;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.Blocks;
import com.futureold.worldgen.world.level.block.HangingMossBlock;

public class PaleMossDecorator extends TreeDecorator {
   public static final MapCodec<PaleMossDecorator> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("leaves_probability").forGetter(p -> p.leavesProbability),
            Codec.floatRange(0.0F, 1.0F).fieldOf("trunk_probability").forGetter(p -> p.trunkProbability),
            Codec.floatRange(0.0F, 1.0F).fieldOf("ground_probability").forGetter(p -> p.groundProbability)
         )
         .apply(i, PaleMossDecorator::new)
   );
   private final float leavesProbability;
   private final float trunkProbability;
   private final float groundProbability;

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.PALE_MOSS;
   }

   public PaleMossDecorator(final float leavesProbability, final float trunkProbability, final float groundProbability) {
      this.leavesProbability = leavesProbability;
      this.trunkProbability = trunkProbability;
      this.groundProbability = groundProbability;
   }

   @Override
   public void place(final TreeDecorator.Context context) {
      RandomSource random = context.random();
      WorldGenLevel level = context.level();
      List<BlockPos> logs = Util.shuffledCopy(context.logs(), random);
      if (!logs.isEmpty()) {
         BlockPos origin = Collections.min(logs, Comparator.comparingInt(Vec3i::getY));
         if (random.nextFloat() < this.groundProbability) {
         }

         context.logs().forEach(pos -> {
            if (random.nextFloat() < this.trunkProbability) {
               BlockPos down = pos.below();
               if (context.isAir(down)) {
                  addMossHanger(down, context);
               }
            }
         });
         context.leaves().forEach(pos -> {
            if (random.nextFloat() < this.leavesProbability) {
               BlockPos down = pos.below();
               if (context.isAir(down)) {
                  addMossHanger(down, context);
               }
            }
         });
      }
   }

   private static void addMossHanger(BlockPos pos, final TreeDecorator.Context context) {
      while (context.isAir(pos.below()) && !(context.random().nextFloat() < 0.5)) {
         context.setBlock(pos, Blocks.PALE_HANGING_MOSS.defaultBlockState().setValue(HangingMossBlock.TIP, false));
         pos = pos.below();
      }

      context.setBlock(pos, Blocks.PALE_HANGING_MOSS.defaultBlockState().setValue(HangingMossBlock.TIP, true));
   }
}
