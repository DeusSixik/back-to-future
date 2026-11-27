// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.blockpredicates.WouldSurvivePredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.block.state.BlockState;

public class WouldSurvivePredicate implements BlockPredicate {
   public static final MapCodec<WouldSurvivePredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Vec3i.offsetCodec(16).optionalFieldOf("offset", Vec3i.ZERO).forGetter(c -> c.offset), BlockState.CODEC.fieldOf("state").forGetter(c -> c.state)
         )
         .apply(i, WouldSurvivePredicate::new)
   );
   private final Vec3i offset;
   private final BlockState state;

   public WouldSurvivePredicate(final Vec3i offset, final BlockState state) {
      this.offset = offset;
      this.state = state;
   }

   public boolean test(final LevelAccessor level, final BlockPos origin) {
      return this.state.canSurvive(level, origin.offset(this.offset));
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.WOULD_SURVIVE;
   }
}
