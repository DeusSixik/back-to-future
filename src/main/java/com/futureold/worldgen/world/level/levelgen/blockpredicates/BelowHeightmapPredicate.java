// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.blockpredicates.BelowHeightmapPredicate (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.blockpredicates;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.LevelAccessor;
import com.futureold.worldgen.world.level.levelgen.Heightmap;

public record BelowHeightmapPredicate(Heightmap.Types heightmap) implements BlockPredicate {
   public static final MapCodec<BelowHeightmapPredicate> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Heightmap.Types.CODEC.fieldOf("heightmap").forGetter(BelowHeightmapPredicate::heightmap)).apply(i, BelowHeightmapPredicate::new)
   );

   public boolean test(final LevelAccessor level, final BlockPos origin) {
      return origin.getY() < level.getHeight(this.heightmap, origin.getX(), origin.getZ());
   }

   @Override
   public BlockPredicateType<?> type() {
      return BlockPredicateType.BELOW_HEIGHTMAP;
   }
}
