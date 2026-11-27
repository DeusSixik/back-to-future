// Ported from Minecraft 26.3: net.minecraft.world.level.levelgen.feature.CuboidPlacement (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.feature;

import com.futureold.worldgen.serialization.Codec;
import com.futureold.worldgen.serialization.MapCodec;
import com.futureold.worldgen.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.valueproviders.IntProvider;
import com.futureold.worldgen.util.valueproviders.IntProviders;
import com.futureold.worldgen.world.level.levelgen.placement.PlacementContext;
import com.futureold.worldgen.world.level.levelgen.placement.PlacementModifier;

public record CuboidPlacement(IntProvider xzSize, IntProvider ySize, boolean includeEdges, boolean includeInterior) implements PlacementModifier {
   public static final MapCodec<CuboidPlacement> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            IntProviders.codec(1, 16).fieldOf("xz_size").forGetter(CuboidPlacement::xzSize),
            IntProviders.codec(1, 16).fieldOf("y_size").forGetter(CuboidPlacement::ySize),
            Codec.BOOL.optionalFieldOf("include_edges", true).forGetter(CuboidPlacement::includeEdges),
            Codec.BOOL.optionalFieldOf("include_interior", true).forGetter(CuboidPlacement::includeInterior)
         )
         .apply(i, CuboidPlacement::new)
   );

   @Override
   public MapCodec<CuboidPlacement> codec() {
      return CODEC;
   }

   @Override
   public void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
      int height = this.ySize.sample(random);
      int width = this.xzSize.sample(random);
      int length = this.xzSize.sample(random);
      BlockPos.MutableBlockPos mutPos = origin.mutable();

      for (int x = 0; x <= width; x++) {
         for (int y = 0; y <= height; y++) {
            for (int z = 0; z <= length; z++) {
               mutPos.set(x + origin.getX(), y + origin.getY(), z + origin.getZ());
               if ((this.includeEdges || x != 0 && x != width || y != 0 && y != height)
                  && (this.includeEdges || z != 0 && z != length || y != 0 && y != height)
                  && (this.includeEdges || x != 0 && x != width || z != 0 && z != length)
                  && (this.includeInterior || x == 0 || x == width || y == 0 || y == height || z == 0 || z == length)) {
                  output.accept(mutPos.immutable());
               }
            }
         }
      }
   }
}
