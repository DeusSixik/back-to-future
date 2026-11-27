// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.blockpredicates.SolidPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.world.level.block.state.BlockState;

@Deprecated
public class SolidPredicate extends StateTestingPredicate {
   public static final MapCodec<SolidPredicate> CODEC = RecordCodecBuilder.mapCodec(i -> stateTestingCodec(i).apply(i, SolidPredicate::new));

   public SolidPredicate(final Vec3i offset) {
      super(offset);
   }

   @Override
   protected boolean test(final BlockState state) {
      return state.isSolid();
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.SOLID;
   }
}
