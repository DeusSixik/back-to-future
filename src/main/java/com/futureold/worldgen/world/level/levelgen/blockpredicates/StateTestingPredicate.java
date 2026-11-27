// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.blockpredicates.StateTestingPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.datafixers.Products.P1;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder.Instance;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder.Mu;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockState;

public abstract class StateTestingPredicate implements BlockPredicate {
   protected final Vec3i offset;

   protected static <P extends StateTestingPredicate> P1<Mu<P>, Vec3i> stateTestingCodec(final Instance<P> instance) {
      return instance.group(Vec3i.offsetCodec(16).optionalFieldOf("offset", Vec3i.ZERO).forGetter(c -> c.offset));
   }

   protected StateTestingPredicate(final Vec3i offset) {
      this.offset = offset;
   }

   public final boolean test(final LevelAccessor level, final BlockPos origin) {
      return this.test(level.getBlockState(origin.offset(this.offset)));
   }

   protected abstract boolean test(final BlockState state);
}
