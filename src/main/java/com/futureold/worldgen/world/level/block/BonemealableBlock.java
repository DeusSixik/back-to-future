// Ported from Minecraft 26.3: net.minecraft.world.level.block.BonemealableBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import java.util.List;
import java.util.Optional;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.block.state.BlockState;

public interface BonemealableBlock {
   boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source);

   static boolean hasSpreadableNeighbourPos(final LevelReader level, final BlockPos pos, final BlockState blockToPlace) {
      return getSpreadableNeighbourPos(Direction.Plane.HORIZONTAL.stream().toList(), level, pos, blockToPlace).isPresent();
   }

   private static Optional<BlockPos> getSpreadableNeighbourPos(
      final List<Direction> directions, final LevelReader level, final BlockPos pos, final BlockState blockToPlace
   ) {
      for (Direction direction : directions) {
         BlockPos neighbourPos = pos.relative(direction);
         if (level.isEmptyBlock(neighbourPos) && blockToPlace.canSurvive(level, neighbourPos)) {
            return Optional.of(neighbourPos);
         }
      }

      return Optional.empty();
   }

   default BlockPos getParticlePos(final BlockPos blockPos) {
      return switch (this.getType()) {
         case NEIGHBOR_SPREADER -> blockPos.above();
         case GROWER -> blockPos;
      };
   }

   default BonemealableBlock.Type getType() {
      return BonemealableBlock.Type.GROWER;
   }

   enum Type {
      NEIGHBOR_SPREADER,
      GROWER;
   }
}
