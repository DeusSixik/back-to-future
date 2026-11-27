// Ported from Minecraft 26.3: net.minecraft.world.phys.shapes.SliceShape (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.phys.shapes;

import com.futureold.worldgen.fastutil.doubles.DoubleList;
import com.futureold.worldgen.core.Direction;

public class SliceShape extends VoxelShape {
   private final VoxelShape delegate;
   private final Direction.Axis axis;
   private static final DoubleList SLICE_COORDS = new CubePointRange(1);

   public SliceShape(final VoxelShape delegate, final Direction.Axis axis, final int point) {
      super(makeSlice(delegate.shape, axis, point));
      this.delegate = delegate;
      this.axis = axis;
   }

   private static DiscreteVoxelShape makeSlice(final DiscreteVoxelShape delegate, final Direction.Axis axis, final int point) {
      return new SubShape(
         delegate,
         axis.choose(point, 0, 0),
         axis.choose(0, point, 0),
         axis.choose(0, 0, point),
         axis.choose(point + 1, delegate.xSize, delegate.xSize),
         axis.choose(delegate.ySize, point + 1, delegate.ySize),
         axis.choose(delegate.zSize, delegate.zSize, point + 1)
      );
   }

   @Override
   public DoubleList getCoords(final Direction.Axis axis) {
      return axis == this.axis ? SLICE_COORDS : this.delegate.getCoords(axis);
   }
}
