// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.blockpredicates.AnyOfPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelAccessor;

public class AnyOfPredicate extends CombiningPredicate {
   public static final MapCodec<AnyOfPredicate> CODEC = codec(AnyOfPredicate::new);

   public AnyOfPredicate(final List<BlockPredicate> predicates) {
      super(predicates);
   }

   public boolean test(final LevelAccessor level, final BlockPos origin) {
      for (BlockPredicate predicate : this.predicates) {
         if (predicate.test(level, origin)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.ANY_OF;
   }
}
