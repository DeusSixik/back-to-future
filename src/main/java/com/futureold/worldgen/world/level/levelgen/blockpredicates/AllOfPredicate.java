// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.blockpredicates.AllOfPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import java.util.List;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelAccessor;

public class AllOfPredicate extends CombiningPredicate {
   public static final MapCodec<AllOfPredicate> CODEC = codec(AllOfPredicate::new);

   public AllOfPredicate(final List<BlockPredicate> predicates) {
      super(predicates);
   }

   public boolean test(final LevelAccessor level, final BlockPos origin) {
      for (BlockPredicate predicate : this.predicates) {
         if (!predicate.test(level, origin)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.ALL_OF;
   }
}
