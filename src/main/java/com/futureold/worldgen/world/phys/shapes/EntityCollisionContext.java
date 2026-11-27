package com.futureold.worldgen.world.phys.shapes;

import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.world.level.CollisionGetter;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.material.FluidState;

/** Shim of 26.3's {@code EntityCollisionContext}: generation has no entity, only the empty contexts (26.3's code). */
public class EntityCollisionContext implements CollisionContext {
   private final boolean descending;
   private final double entityBottom;
   private final boolean placement;
   private final boolean alwaysCollideWithFluid;

   protected EntityCollisionContext(final boolean descending, final boolean placement, final double entityBottom, final boolean alwaysCollideWithFluid) {
      this.descending = descending;
      this.entityBottom = entityBottom;
      this.placement = placement;
      this.alwaysCollideWithFluid = alwaysCollideWithFluid;
   }

   @Override
   public boolean alwaysCollideWithFluid() {
      return this.alwaysCollideWithFluid;
   }

   @Override
   public boolean canStandOnFluid(final FluidState fluidStateAbove, final FluidState fluid) {
      return false; // futureold: no entity in generation
   }

   @Override
   public VoxelShape getCollisionShape(final BlockState state, final CollisionGetter collisionGetter, final BlockPos pos) {
      return state.getCollisionShape(collisionGetter, pos, this);
   }

   @Override
   public boolean isDescending() {
      return this.descending;
   }

   @Override
   public boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean defaultValue) {
      return this.entityBottom > pos.getY() + shape.max(Direction.Axis.Y) - 1.0E-5F;
   }

   @Override
   public boolean isPlacement() {
      return this.placement;
   }

   protected static class Empty extends EntityCollisionContext {
      protected static final CollisionContext WITHOUT_FLUID_COLLISIONS = new EntityCollisionContext.Empty(false);
      protected static final CollisionContext WITH_FLUID_COLLISIONS = new EntityCollisionContext.Empty(true);

      public Empty(final boolean alwaysCollideWithFluid) {
         super(false, false, -Double.MAX_VALUE, alwaysCollideWithFluid);
      }

      @Override
      public boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean defaultValue) {
         return defaultValue;
      }
   }
}
