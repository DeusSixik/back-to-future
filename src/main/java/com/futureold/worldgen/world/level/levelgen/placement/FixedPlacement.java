// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.placement.FixedPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.SectionPos;
import com.futureold.worldgen.util.RandomSource;

public record FixedPlacement(List<BlockPos> positions) implements PlacementModifier {
   public static final MapCodec<FixedPlacement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(BlockPos.CODEC.listOf().fieldOf("positions").forGetter(c -> c.positions)).apply(i, FixedPlacement::new)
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

   private static boolean isSameChunk(final int chunkX, final int chunkZ, final BlockPos position) {
      return chunkX == SectionPos.blockToSectionCoord(position.getX()) && chunkZ == SectionPos.blockToSectionCoord(position.getZ());
   }

   @Override
   public MapCodec<FixedPlacement> codec() {
      return CODEC;
   }
}
