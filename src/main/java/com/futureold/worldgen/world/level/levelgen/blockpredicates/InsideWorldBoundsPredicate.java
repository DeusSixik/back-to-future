// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.blockpredicates.InsideWorldBoundsPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.world.level.LevelAccessor;

public class InsideWorldBoundsPredicate implements BlockPredicate {
   public static final MapCodec<InsideWorldBoundsPredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Vec3i.offsetCodec(16).optionalFieldOf("offset", BlockPos.ZERO).forGetter(c -> c.offset)).apply(i, InsideWorldBoundsPredicate::new)
   );
   private final Vec3i offset;

   public InsideWorldBoundsPredicate(final Vec3i offset) {
      this.offset = offset;
   }

   public boolean test(final LevelAccessor worldGenLevel, final BlockPos blockPos) {
      return worldGenLevel.isInsideBuildHeight(blockPos.offset(this.offset));
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.INSIDE_WORLD_BOUNDS;
   }
}
