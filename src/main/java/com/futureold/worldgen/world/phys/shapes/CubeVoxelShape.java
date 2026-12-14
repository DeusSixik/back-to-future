// Ported from Minecraft 26.4: net.minecraft.world.phys.shapes.CubeVoxelShape (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.phys.shapes;

import com.futureold.worldgen.fastutil.doubles.DoubleList;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.Mth;

public final class CubeVoxelShape extends VoxelShape {
   public CubeVoxelShape(final DiscreteVoxelShape shape) {
      super(shape);
   }

   @Override
   public DoubleList getCoords(final Direction.Axis axis) {
      return new CubePointRange(this.shape.getSize(axis));
   }

   @Override
   protected int findIndex(final Direction.Axis axis, final double coord) {
      int size = this.shape.getSize(axis);
      return Mth.floor(Math.clamp(coord * size, -1.0, size));
   }
}
