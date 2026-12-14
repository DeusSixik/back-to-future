// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.blockpredicates.NotPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelAccessor;

public class NotPredicate implements BlockPredicate {
   public static final MapCodec<NotPredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(BlockPredicate.CODEC.fieldOf("predicate").forGetter(p -> p.predicate)).apply(i, NotPredicate::new)
   );
   private final BlockPredicate predicate;

   public NotPredicate(final BlockPredicate predicate) {
      this.predicate = predicate;
   }

   public boolean test(final LevelAccessor level, final BlockPos origin) {
      return !this.predicate.test(level, origin);
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.NOT;
   }
}
