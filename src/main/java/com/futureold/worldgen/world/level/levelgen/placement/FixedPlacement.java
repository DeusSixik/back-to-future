// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.placement.FixedPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.SectionPos;
import com.futureold.worldgen.util.ExtraCodecs;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.RandomSource;

public record FixedPlacement(List<BlockPos> positions) implements PlacementModifier {
   public static final MapCodec<FixedPlacement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(ExtraCodecs.nonEmptyList(BlockPos.CODEC.listOf()).fieldOf("positions").forGetter(c -> c.positions)).apply(i, FixedPlacement::new)
   );

   public static FixedPlacement of(final BlockPos... pos) {
      return new FixedPlacement(List.of(pos));
   }

   @Override
   public void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
      int chunkX = SectionPos.blockToSectionCoord(origin.getX());
      int chunkZ = SectionPos.blockToSectionCoord(origin.getZ());

      for (BlockPos position : this.positions) {
         if (isSameChunk(chunkX, chunkZ, position)) {
            output.accept(position);
         }
      }
   }

   @Override
   public InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
      int minInputSection = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(inputDomain.minInclusive()));
      int maxInputSection = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(inputDomain.maxInclusive()));
      int minInclusive = Integer.MAX_VALUE;
      int maxInclusive = Integer.MIN_VALUE;

      for (BlockPos position : this.positions) {
         int x = SectionPos.sectionRelative(position.getX());
         int z = SectionPos.sectionRelative(position.getZ());
         minInclusive = Math.min(minInputSection + Math.min(x, z), minInclusive);
         maxInclusive = Math.max(maxInputSection + Math.max(x, z), maxInclusive);
      }

      return new InclusiveRange<>(minInclusive, maxInclusive);
   }

   private static boolean isSameChunk(final int chunkX, final int chunkZ, final BlockPos position) {
      return chunkX == SectionPos.blockToSectionCoord(position.getX()) && chunkZ == SectionPos.blockToSectionCoord(position.getZ());
   }

   @Override
   public MapCodec<FixedPlacement> codec() {
      return CODEC;
   }
}
