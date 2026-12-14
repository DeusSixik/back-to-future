// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.blockpredicates.UnobstructedPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Vec3i;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.phys.shapes.Shapes;

public record UnobstructedPredicate(Vec3i offset) implements BlockPredicate {
   public static final MapCodec<UnobstructedPredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Vec3i.CODEC.optionalFieldOf("offset", Vec3i.ZERO).forGetter(UnobstructedPredicate::offset)).apply(i, UnobstructedPredicate::new)
   );

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.UNOBSTRUCTED;
   }

   public boolean test(final LevelAccessor worldGenLevel, final BlockPos pos) {
      return worldGenLevel.isUnobstructed(null, Shapes.block().move(pos));
   }
}
