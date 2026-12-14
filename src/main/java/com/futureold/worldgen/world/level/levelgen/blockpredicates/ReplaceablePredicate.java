// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.blockpredicates.ReplaceablePredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class ReplaceablePredicate extends StateTestingPredicate {
   public static final MapCodec<ReplaceablePredicate> CODEC = RecordCodecBuilder.mapCodec(i -> stateTestingCodec(i).apply(i, ReplaceablePredicate::new));

   public ReplaceablePredicate(final Vec3i offset) {
      super(offset);
   }

   @Override
   protected boolean test(final BlockState state) {
      return state.canBeReplaced();
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.REPLACEABLE;
   }
}
