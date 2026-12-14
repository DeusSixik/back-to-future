// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.placement.RandomlySelectedPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;

public record RandomlySelectedPlacement(List<PlacementModifier> placements) implements PlacementModifier {
   public static final MapCodec<RandomlySelectedPlacement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(ExtraCodecs.nonEmptyList(PlacementModifier.CODEC.listOf()).fieldOf("placements").forGetter(RandomlySelectedPlacement::placements))
         .apply(i, RandomlySelectedPlacement::new)
   );

   public RandomlySelectedPlacement(final PlacementModifier... placements) {
      this(List.of(placements));
   }

   @Override
   public void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
      Util.getRandom(this.placements, random).modify(context, random, origin, output);
   }

   @Override
   public InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
      int minInclusive = Integer.MAX_VALUE;
      int maxInclusive = Integer.MIN_VALUE;

      for (PlacementModifier placement : this.placements) {
         InclusiveRange<Integer> placementDomain = placement.modifyXzDomain(inputDomain);
         minInclusive = Math.min(placementDomain.minInclusive(), minInclusive);
         maxInclusive = Math.max(placementDomain.maxInclusive(), maxInclusive);
      }

      return new InclusiveRange<>(minInclusive, maxInclusive);
   }

   @Override
   public MapCodec<RandomlySelectedPlacement> codec() {
      return CODEC;
   }
}
