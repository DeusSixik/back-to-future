// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.placement.HeightRangePlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;
import com.futureold.worldgen.world.level.levelgen.heightproviders.HeightProvider;
import com.futureold.worldgen.world.level.levelgen.heightproviders.TrapezoidHeight;
import com.futureold.worldgen.world.level.levelgen.heightproviders.UniformHeight;

public record HeightRangePlacement(HeightProvider height) implements PlacementModifier {
   public static final MapCodec<HeightRangePlacement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(HeightProvider.CODEC.fieldOf("height").forGetter(HeightRangePlacement::height)).apply(i, HeightRangePlacement::new)
   );

   public static HeightRangePlacement of(final HeightProvider height) {
      return new HeightRangePlacement(height);
   }

   public static HeightRangePlacement uniform(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
      return of(UniformHeight.of(minInclusive, maxInclusive));
   }

   public static HeightRangePlacement triangle(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
      return of(TrapezoidHeight.of(minInclusive, maxInclusive));
   }

   @Override
   public void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
      output.accept(origin.atY(context.verticalAnchorContext().y(this.height.sample(random, context.verticalAnchorContext()))) /* futureold: LowWorld */);
   }

   @Override
   public InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
      return inputDomain;
   }

   @Override
   public MapCodec<HeightRangePlacement> codec() {
      return CODEC;
   }
}
