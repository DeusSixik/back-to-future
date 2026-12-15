// Ported from Minecraft 26.4: net.minecraft.world.level.levelgen.placement.PlacementContext (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.levelgen.placement;

import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.WorldGenLevel;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.chunk.ChunkGenerator;
import com.futureold.worldgen.world.level.levelgen.Heightmap;
import com.futureold.worldgen.world.level.levelgen.VerticalAnchor;

public record PlacementContext(VerticalAnchor.Context verticalAnchorContext, WorldGenLevel level, ChunkGenerator generator, Optional<PlacedFeature> topFeature) {
   public PlacementContext(final WorldGenLevel level, final ChunkGenerator generator, final Optional<PlacedFeature> topFeature) {
      this(VerticalAnchor.Context.placing(generator, level) /* futureold: LowWorld */, level, generator, topFeature);
   }

   public int getHeight(final Heightmap.Types type, final int x, final int z) {
      return this.level.getHeight(type, x, z);
   }

   public BlockState getBlockState(final BlockPos pos) {
      return this.level.getBlockState(pos);
   }

   public int getMinY() {
      return this.level.getMinY();
   }
}
