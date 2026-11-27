// Ported from Minecraft 26.3: net.minecraft.world.phys.shapes.PositionCollisionContext (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.phys.shapes;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.CollisionGetter;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.FluidState;

public class PositionCollisionContext implements CollisionContext {
   private final double y;

   public PositionCollisionContext(final double y) {
      this.y = y;
   }

   @Override
   public boolean isDescending() {
      return false;
   }

   @Override
   public boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean defaultValue) {
      return this.y > pos.getY() + shape.max(Direction.Axis.Y) - 1.0E-5F;
   }

   @Override
   public boolean alwaysCollideWithFluid() {
      return false;
   }

   @Override
   public boolean canStandOnFluid(final FluidState fluidStateAbove, final FluidState fluid) {
      return false;
   }

   @Override
   public VoxelShape getCollisionShape(final BlockState state, final CollisionGetter collisionGetter, final BlockPos pos) {
      return state.getCollisionShape(collisionGetter, pos, this);
   }
}
