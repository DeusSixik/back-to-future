// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.placement.HeightmapPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.InclusiveRange;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.world.level.levelgen.Heightmap;

public record HeightmapPlacement(Heightmap.Types heightmap) implements PlacementModifier {
   public static final MapCodec<HeightmapPlacement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(Heightmap.Types.CODEC.fieldOf("heightmap").forGetter(HeightmapPlacement::heightmap)).apply(i, HeightmapPlacement::new)
   );

   public static HeightmapPlacement onHeightmap(final Heightmap.Types heightmap) {
      return new HeightmapPlacement(heightmap);
   }

   @Override
   public void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
      int x = origin.getX();
      int z = origin.getZ();
      int height = context.getHeight(this.heightmap, x, z);
      if (height > context.getMinY()) {
         output.accept(new BlockPos(x, height, z));
      }
   }

   @Override
   public InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
      return inputDomain;
   }

   @Override
   public MapCodec<HeightmapPlacement> codec() {
      return CODEC;
   }
}
