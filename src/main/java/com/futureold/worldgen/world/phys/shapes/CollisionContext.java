// Ported from Minecraft 26.3: net.minecraft.world.phys.shapes.CollisionContext (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.phys.shapes;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.world.level.CollisionGetter;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.FluidState;

public interface CollisionContext {
   static CollisionContext empty() {
      return EntityCollisionContext.Empty.WITHOUT_FLUID_COLLISIONS;
   }

   static CollisionContext emptyWithFluidCollisions() {
      return EntityCollisionContext.Empty.WITH_FLUID_COLLISIONS;
   }

   static CollisionContext positionContext(final double y) {
      return new PositionCollisionContext(y);
   }

   boolean isDescending();

   boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean defaultValue);

   boolean alwaysCollideWithFluid();

   boolean canStandOnFluid(final FluidState fluidStateAbove, final FluidState fluid);

   VoxelShape getCollisionShape(BlockState state, CollisionGetter collisionGetter, BlockPos pos);

   default boolean isPlacement() {
      return false;
   }
}
