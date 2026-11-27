// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.placement.RandomChancePlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;

public record RandomChancePlacement(float chance) implements PlacementFilter {
   public static final MapCodec<RandomChancePlacement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(RandomChancePlacement::chance)).apply(i, RandomChancePlacement::new)
   );

   @Override
   public MapCodec<RandomChancePlacement> codec() {
      return CODEC;
   }

   @Override
   public boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos origin) {
      return random.nextFloat() < this.chance;
   }
}
